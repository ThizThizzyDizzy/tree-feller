package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v26_r1;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitConnector;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitApiConnector;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

/** Direct API integration for 26_R1. */
public final class BukkitApiConnectorV26_R1 implements BukkitApiConnector {
    @Override
    public Enchantment enchantment(String name) {
        Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
        return enchantment != null ? enchantment : Enchantment.getByName(name.toUpperCase(Locale.ROOT));
    }
    @Override
    public boolean extendedReach() {
        return true;
    }
    @Override
    public ItemStack reachItem(TestItem fixture) {
        ItemStack stack = new ItemStack(Material.matchMaterial(fixture.material));
        ItemMeta meta = stack.getItemMeta();
        for (TestItem.AttributeModifier entry : fixture.attributeModifiers())
            meta.addAttributeModifier(Attribute.BLOCK_INTERACTION_RANGE,
                    new AttributeModifier(NamespacedKey.fromString(entry.id), entry.amount, Operation.ADD_NUMBER,
                            EquipmentSlotGroup.HAND));
        stack.setItemMeta(meta);
        return stack;
    }
    @Override
    public ItemStack canBreakItem(TestItem fixture) {
        String blocks = fixture.canBreakBlocks();
        return Bukkit.getItemFactory().createItemStack(fixture.material + "[can_break={blocks:" + blocks + "}]");
    }
    @Override
    public void unbreakable(ItemMeta meta) {
        meta.setUnbreakable(true);
    }
    @Override
    public void customModelData(ItemMeta meta, Integer value) {
        meta.setCustomModelData(value);
    }
    @Override
    public Runnable preventItemPickup(Player player) {
        Listener listener = new Listener() {};
        Bukkit.getPluginManager().registerEvent(
                EntityPickupItemEvent.class, listener, EventPriority.HIGHEST, (ignored, event) -> {
                    EntityPickupItemEvent pickup = (EntityPickupItemEvent) event;
                    if (pickup.getEntity().equals(player))
                        pickup.setCancelled(true);
                }, Bukkit.getPluginManager().getPlugin("treefeller"));
        return () -> HandlerList.unregisterAll(listener);
    }
    @Override
    public void disableAI(LivingEntity entity) {
        entity.setAI(false);
    }
    @Override
    public String biome(World world, int x, int y, int z) {
        return BukkitConnector.identifiers.biomeKey(world.getBiome(x, y, z));
    }
    @Override
    public void biome(World world, int x, int y, int z, String biome) {
        world.setBiome(x, y, z, (Biome)Identifiers.nativeValue(IdentifierType.BIOME,biome));
    }
    @Override
    public boolean gameRule(World world, boolean mobs, Boolean value) {
        ServerLevel level = ((CraftWorld) world).getHandle();
        GameRule<Boolean> rule = mobs ? GameRules.SPAWN_MOBS : GameRules.ADVANCE_TIME;
        if (value == null)
            return level.getGameRules().get(rule);
        level.getGameRules().set(rule, value, level);
        return true;
    }

    @Override
    public boolean invulnerable(Entity entity) {
        return entity.isInvulnerable();
    }
    @Override
    public boolean gravity(Entity entity) {
        return entity.hasGravity();
    }
    @Override
    public boolean marker(Entity entity) {
        return entity instanceof ArmorStand && ((ArmorStand) entity).isMarker();
    }
    @Override
    public Set<String> markerTags(Entity entity) {
        return entity.getScoreboardTags();
    }
    @Override
    public void registerOutputListeners(
            Listener listener, List<Entity> markers, List<ExplosionObservation> explosions) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("treefeller");
        Bukkit.getPluginManager().registerEvent(
                EntitySpawnEvent.class, listener, EventPriority.MONITOR, (ignored, event) -> {
                    Entity entity = ((EntitySpawnEvent) event).getEntity();
                    if (entity instanceof ArmorStand || entity.getType().name().equals("AREA_EFFECT_CLOUD"))
                        markers.add(entity);
                }, plugin);
        Bukkit.getPluginManager().registerEvent(
                BlockExplodeEvent.class, listener, EventPriority.MONITOR, (ignored, event) -> {
                    BlockExplodeEvent explosion = (BlockExplodeEvent) event;
                    Location p = explosion.getBlock().getLocation();
                    explosions.add(
                            new ExplosionObservation(p.getX(), p.getY(), p.getZ(), explosion.blockList().size()));
                }, plugin);
    }
}
