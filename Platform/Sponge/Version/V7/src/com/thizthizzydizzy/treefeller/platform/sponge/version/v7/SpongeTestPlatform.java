package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.flowpowered.math.vector.Vector3i;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.spongepowered.api.entity.living.Living;
import org.spongepowered.api.event.item.inventory.ChangeInventoryEvent;
import org.spongepowered.api.item.inventory.Inventory;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.entity.Item;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.entity.living.player.gamemode.GameMode;
import org.spongepowered.api.entity.living.player.gamemode.GameModes;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.Order;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.enchantment.EnchantmentType;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.equipment.EquipmentTypes;
import org.spongepowered.api.service.permission.SubjectData;
import org.spongepowered.api.text.Text;
import org.spongepowered.api.util.Tristate;
import org.spongepowered.api.world.BlockChangeFlags;
import org.spongepowered.api.world.World;
import org.spongepowered.api.world.biome.BiomeType;
/** Native integration hooks. The existing Core sequences own setup and assertions. */
public final class SpongeTestPlatform implements ITestPlatform{
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            case LEAF_DISTANCE:case CUSTOM_MODEL_DATA:case DUST_PARTICLE_SIZE:return false;
            default:return true;
        }
    }
    private final TreeFellerSponge plugin;
    SpongeTestPlatform(TreeFellerSponge plugin){this.plugin=plugin;}
    private Player player(String name){return Sponge.getServer().getPlayer(name).orElseThrow(() -> new IllegalArgumentException("Offline test player: "+name));}
    private SpongePlayerConnector state(String name){return plugin.player(player(name));}
    @Override public UUID playerId(String name){return player(name).getUniqueId();}
    @Override public Runnable operator(String name,boolean enabled){return permissions(name,Collections.singletonMap("*",enabled));}
    @Override public Runnable permissions(String name,Map<String,Boolean> values){
        SubjectData data=player(name).getTransientSubjectData();Map<String,Tristate> previous=new LinkedHashMap<>();
        values.forEach((key,value) -> {previous.put(key,data.getPermissions(Collections.emptySet()).containsKey(key)?Tristate.fromBoolean(data.getPermissions(Collections.emptySet()).get(key)):Tristate.UNDEFINED);data.setPermission(Collections.emptySet(),key,Tristate.fromBoolean(value));});
        return () -> previous.forEach((key,value) -> data.setPermission(Collections.emptySet(),key,value));
    }
    @Override public BreakCapture captureBreaks(String name,LongPredicate cancelled){
        List<Long> positions=new ArrayList<>();
        EventListener<ChangeBlockEvent.Break> listener=event -> {if(!event.getCause().first(Player.class).map(p -> p.getName().equals(name)).orElse(false))return;
            event.getTransactions().forEach(t -> {Vector3i p=t.getOriginal().getPosition();long pos=BlockPos.toPos(p.getX(),p.getY(),p.getZ());positions.add(pos);if(cancelled.test(pos))t.setValid(false);});};
        Sponge.getEventManager().registerListener(plugin,ChangeBlockEvent.Break.class,Order.EARLY,listener);
        return new BreakCapture(){public List<Long> positions(){return new ArrayList<>(positions);}public void close(){Sponge.getEventManager().unregisterListeners(listener);}};
    }
    @Override public Runnable freezeRandomTicks(){
        Map<World,String> previous=new LinkedHashMap<>();
        for(World world:Sponge.getServer().getWorlds()){
            previous.put(world,world.getProperties().getGameRule("randomTickSpeed").orElse("3"));
            world.getProperties().setGameRule("randomTickSpeed","0");
        }
        return () -> previous.forEach((world,value) -> world.getProperties().setGameRule("randomTickSpeed",value));
    }
    @Override public ItemCapture captureItems(String name){
        Map<UUID,ItemObservation> candidates=new LinkedHashMap<>();
        Map<UUID,SpawnEntityEvent> latest=new LinkedHashMap<>();
        World world=player(name).getWorld();
        EventListener<SpawnEntityEvent> listener=event -> {
            for(Entity entity:event.getEntities())if(entity instanceof Item&&entity.getWorld()==world){
                Vector3d p=entity.getLocation().getPosition();ItemStack stack=((Item)entity).item().get().createStack();
                latest.put(entity.getUniqueId(),event);
                candidates.putIfAbsent(entity.getUniqueId(),new ItemObservation(p.getX(),p.getY(),p.getZ(),SpongeMaterials.name(stack),stack.getQuantity()));
            }
        };
        Sponge.getEventManager().registerListener(plugin,SpawnEntityEvent.class,Order.FIRST,listener);
        return new ItemCapture(){
            public List<ItemObservation> items(){
                // Observe before filters, then count only entities retained by the final transaction.
                // The later transaction event supersedes preliminary spawns, even after item merges.
                List<ItemObservation> result=new ArrayList<>();
                candidates.forEach((id,item) -> {
                    SpawnEntityEvent event=latest.get(id);
                    if(!event.isCancelled()&&event.getEntities().stream().anyMatch(entity -> entity.getUniqueId().equals(id)))result.add(item);
                });
                return result;
            }
            public void close(){Sponge.getEventManager().unregisterListeners(listener);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new SpongeTestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){return plugin.controls.entries(player(name));}
    @Override public List<ControlSlot> controlSlots(String name){
        List<ControlSlot> slots = new ArrayList<>();
        org.spongepowered.api.item.inventory.Inventory inv = plugin.controls.inventory(player(name));
        if(inv==null)return slots;
        int i = 0;
        for(org.spongepowered.api.item.inventory.Inventory slot : inv.slots()){
            ItemStack item = slot.peek().orElse(null);
            if(item==null||item.isEmpty()){
                slots.add(new ControlSlot(i++, "", 0, "", Collections.emptyList()));
                continue;
            }
            String title = item.get(Keys.DISPLAY_NAME).map(Text::toPlain).orElse("");
            List<String> lore = new ArrayList<>();
            item.get(Keys.ITEM_LORE).ifPresent(lines -> lines.forEach(line -> lore.add(line.toPlain())));
            slots.add(new ControlSlot(i++, SpongeMaterials.name(item), item.getQuantity(), title, lore));
        }
        return slots;
    }
    @Override public void clickControl(String name,int slot){plugin.controls.click(player(name),slot);}
    @Override public void submitControlText(String name,String text){plugin.controls.submit(player(name),text);}
    @Override public void closeControl(String name){player(name).closeInventory();}
    @Override public ITestWorld world(String name){return new TestWorld(player(name).getWorld());}
    @Override public void preparePlayer(String name,boolean survival){Player p=player(name);p.offer(Keys.GAME_MODE,survival?GameModes.SURVIVAL:GameModes.CREATIVE);p.getInventory().clear();p.equip(EquipmentTypes.MAIN_HAND,SpongeMaterials.item("iron_axe"));p.offer(Keys.HEALTH,p.get(Keys.MAX_HEALTH).get());p.offer(Keys.FOOD_LEVEL,20);p.offer(Keys.FALL_DISTANCE,0f);}
    @Override public void setPlayerGameMode(String name,PlayerGameMode mode){player(name).offer(Keys.GAME_MODE,Sponge.getRegistry().getType(GameMode.class,mode.name().toLowerCase(Locale.ROOT)).get());}
    @Override public void setPlayerSneaking(String name,boolean sneaking){player(name).offer(Keys.IS_SNEAKING,sneaking);}
    @Override public boolean supportsMaterial(String material){return SpongeMaterials.items.containsKey(SpongeMaterials.name(material))||SpongeMaterials.blocks.containsKey(SpongeMaterials.name(material));}
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public boolean usesItemComponents(){return false;}
    @Override public void equipItem(String name,String definition){
        TestItem fixture=new TestItem(definition);ItemStack item=SpongeMaterials.item(fixture.material);
        if(fixture.components.hasPath("custom_name"))item.offer(Keys.DISPLAY_NAME,Text.of(fixture.components.getString("custom_name")));
        if(fixture.components.hasPath("lore")){List<Text> lore=new ArrayList<>();fixture.components.getStringList("lore").forEach(line -> lore.add(Text.of(line)));item.offer(Keys.ITEM_LORE,lore);}
        if(fixture.components.hasPath("unbreakable"))item.offer(Keys.UNBREAKABLE,true);
        if(fixture.components.hasPath("damage"))new SpongeItemConnector(item).setDamage(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){List<Enchantment> enchantments=new ArrayList<>();fixture.components.getConfig("enchantments").root().forEach((key,value) -> enchantments.add(Enchantment.of(Sponge.getRegistry().getType(EnchantmentType.class,key).get(),((Number)value.unwrapped()).intValue())));item.offer(Keys.ITEM_ENCHANTMENTS,enchantments);}
        if(fixture.components.hasPath("tooltip_display.hidden_components"))for(String component:fixture.components.getStringList("tooltip_display.hidden_components")){
            if(!component.equals("minecraft:enchantments"))throw new IllegalArgumentException("Unknown fixture tooltip component: "+component);
            item.offer(Keys.HIDE_ENCHANTMENTS,true);
        }
        if(fixture.components.hasPath("can_break"))item=SpongeNbt.item(fixture.legacyCanDestroy(SpongeNbt.INSTANCE,SpongeNbt.item(item),material -> SpongeMaterials.block(material).getType().getId()));
        if(fixture.customData!=null){
            NbtCompound serialized=NbtCompound.read(SpongeNbt.item(item));
            NbtCompound data=NbtCompound.read(SpongeNbt.INSTANCE.parse(fixture.customData));
            item=SpongeNbt.item(serialized.withChild("tag",serialized.child("tag").merge(data)).bytes());
        }
        player(name).equip(EquipmentTypes.MAIN_HAND,item);
    }
    @Override public void setCustomModelData(String name,Integer value){}
    @Override public Runnable preventItemPickup(String name){
        EventListener<ChangeInventoryEvent.Pickup> listener=event -> {if(event.getCause().contains(player(name)))event.setCancelled(true);};
        Sponge.getEventManager().registerListener(plugin,ChangeInventoryEvent.Pickup.class,listener);
        return () -> Sponge.getEventManager().unregisterListeners(listener);
    }
    @Override public void setToolCount(String name,int count){IItemConnector item=tool(name);item.setCount(count);state(name).setTool(item);}
    @Override public void setPlayerLevels(String name,int food,float health,float saturation){SpongePlayerConnector p=state(name);p.setFoodLevel(food);p.setHealth(health);p.setSaturationLevel(saturation);p.setExhaustion(0);}
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name,String material){int count=0;for(Inventory slot:player(name).getInventory().slots()){ItemStack item=slot.peek().orElse(ItemStack.empty());if(item.getType().equals(SpongeMaterials.item(material).getType()))count+=item.getQuantity();}return count;}
    @Override public void setInventoryItem(String name,int slot,String material,int count){ItemStack item=SpongeMaterials.item(material);item.setQuantity(count);state(name).setInventoryItem(slot,new SpongeItemConnector(item));}
    @Override public void prepareCamera(String name){preparePlayer(name,false);player(name).offer(Keys.CAN_FLY,true);player(name).offer(Keys.IS_FLYING,true);}
    @Override public void showTestStatus(String name,String message){player(name).sendMessage(Text.of("[TreeFeller test] "+message));}
    private final class TestWorld implements ITestWorld{
        final World world;final SpongeWorldConnector state;
        TestWorld(World world){this.world=world;state=plugin.world(world);}
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return SpongeMaterials.blocks.containsKey(SpongeMaterials.name(material));}
        @Override public void setBlock(int x,int y,int z,String material,BlockAxis axis,int leafDistance){BlockState block=SpongeMaterials.block(material);if(axis!=null)block=((SpongeSnapshot)new SpongeSnapshot(block).withAxis(axis)).state;world.setBlock(x,y,z,block,BlockChangeFlags.NONE);}
        @Override public void setPersistent(int x,int y,int z,boolean persistent){world.setBlock(x,y,z,world.getBlock(x,y,z).with(Keys.DECAYABLE,!persistent).orElse(world.getBlock(x,y,z)),BlockChangeFlags.NONE);}
        @Override public String blockState(int x,int y,int z){return world.getBlock(x,y,z).getId();}
        @Override public boolean isMaterial(int x,int y,int z,String material){return SpongeMaterials.name(world.getBlock(x,y,z)).equals(SpongeMaterials.name(SpongeMaterials.block(material)));}
        @Override public List<FallingObservation> fallingBlocks(){List<FallingObservation> result=new ArrayList<>();for(Entity e:world.getEntities())if(!e.isRemoved()&&e.getType()==EntityTypes.FALLING_BLOCK){Vector3d p=e.getLocation().getPosition(),v=e.getVelocity();result.add(new FallingObservation(p.getX(),p.getY(),p.getZ(),v.getX(),v.getY(),v.getZ(),SpongeMaterials.name(e.get(Keys.FALLING_BLOCK_STATE).get())));}return result;}
        @Override public void removeFallingBlocks(){for(Entity e:world.getEntities())if(!e.isRemoved()&&e.getType()==EntityTypes.FALLING_BLOCK){SpongeFallingBlock handle=plugin.falling.get(e.getUniqueId());if(handle==null)e.remove();else handle.remove();}}
        @Override public int fireCount(int minX,int minY,int minZ,int maxX,int maxY,int maxZ){int count=0;for(int x=minX;x<=maxX;x++)for(int y=minY;y<=maxY;y++)for(int z=minZ;z<=maxZ;z++)if(isMaterial(x,y,z,"fire"))count++;return count;}
        @Override public TestTarget spawnTarget(double x,double y,double z){Entity target=world.createEntity(EntityTypes.VILLAGER,new Vector3d(x,y,z));target.offer(Keys.AI_ENABLED,false);target.offer(Keys.HEALTH,20d);world.spawnEntity(target);return new TestTarget(){public float health(){return target.get(Keys.HEALTH).orElse(0d).floatValue();}public void remove(){target.remove();}};}
        private boolean inside(Entity e,int a,int b,int c,int d,int f,int g){Vector3d p=e.getLocation().getPosition();return p.getX()>=a&&p.getY()>=b&&p.getZ()>=c&&p.getX()<=d&&p.getY()<=f&&p.getZ()<=g;}
        @Override public int droppedItemCount(IItemDefinition definition,int a,int b,int c,int d,int f,int g){int count=0;for(Entity e:world.getEntities())if(!e.isRemoved()&&e instanceof Item&&inside(e,a,b,c,d,f,g)){SpongeItemConnector item=new SpongeItemConnector(((Item)e).item().get().createStack());if(item.matches(definition))count+=item.getCount();}return count;}
        @Override public int droppedItemCount(String material,int a,int b,int c,int d,int f,int g){return droppedItemCount(new SpongeItemDefinition(material),a,b,c,d,f,g);}
        @Override public void removeDroppedItems(int a,int b,int c,int d,int f,int g){for(Entity e:world.getEntities())if(!e.isRemoved()&&e instanceof Item&&inside(e,a,b,c,d,f,g))e.remove();}
        @Override public void loadChunk(int x,int z){world.loadChunk(x,0,z,true);}
        @Override public long fullTime(){return world.getProperties().getWorldTime();}
        @Override public void setFullTime(long ticks){world.getProperties().setWorldTime(ticks);}
        private boolean rule(String name){return Boolean.parseBoolean(world.getProperties().getGameRule(name).orElse("true"));}
        private void rule(String name,boolean value){world.getProperties().setGameRule(name,String.valueOf(value));}
        @Override public boolean daylightCycle(){return rule("doDaylightCycle");}
        @Override public void setDaylightCycle(boolean enabled){rule("doDaylightCycle",enabled);}
        @Override public boolean mobSpawning(){return rule("doMobSpawning");}
        @Override public void setMobSpawning(boolean enabled){rule("doMobSpawning",enabled);}
        @Override public String dimension(){return Identifiers.resolve(IdentifierType.DIMENSION,world.getName());}
        @Override public String biome(int x,int y,int z){return Identifiers.resolve(IdentifierType.BIOME,world.getBiome(x,0,z).getId());}
        @Override public void setBiome(int x,int y,int z,String biome){world.setBiome(x,0,z,Sponge.getRegistry().getType(BiomeType.class,biome).get());}
        @Override public void removeMobs(int minX,int minZ,int maxX,int maxZ){for(Entity e:world.getEntities())if(e instanceof Living&&!(e instanceof Player)&&inside(e,minX,0,minZ,maxX,maxHeight(),maxZ))e.remove();}
        @Override public void daylight(){setFullTime(6000);world.getProperties().setRaining(false);world.getProperties().setThundering(false);}
    }
}
