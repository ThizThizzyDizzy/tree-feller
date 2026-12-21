package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
public class MojangPlayerOpsV1_20_2 implements MojangPlayerOps{
    private static final Field EXHAUSTION = field(FoodData.class, "exhaustionLevel");
    private static final Field CONNECTION = field(ServerCommonPacketListenerImpl.class, "connection");
    private static final Field CHANNEL = field(Connection.class, "channel");
    private static Field field(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    @Override public void sendMessage(ServerPlayer player, String message, boolean actionBar){
        player.sendSystemMessage(Component.literal(message), actionBar);
    }
    @Override public GameType gameMode(ServerPlayer player){return player.gameMode.getGameModeForPlayer();}
    @Override public void setGameMode(ServerPlayer player, GameType mode){player.setGameMode(mode);}
    @Override public double getFallDistance(Entity entity){return entity.fallDistance;}
    @Override public void setFallDistance(Entity entity, double distance){entity.fallDistance = (float)distance;}
    @Override public void damageEntity(ServerLevel level, LivingEntity target, float damage){
        target.hurt(level.damageSources().generic(), damage);
    }
    @Override public void damageFalling(ServerLevel level, Entity source, LivingEntity target, float damage){
        target.hurt(level.damageSources().fallingBlock(source), damage);
    }
    @Override public void setExhaustion(ServerPlayer player, float exhaustion){
        try{EXHAUSTION.setFloat(player.getFoodData(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(ServerPlayer player){
        try{return EXHAUSTION.getFloat(player.getFoodData());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public boolean isOperator(MinecraftServer server, ServerPlayer player){
        return server.getPlayerList().isOp(player.getGameProfile());
    }
    @Override public ServerLevel playerWorld(ServerPlayer player){return player.serverLevel();}
    @Override public void sendBlockChange(ServerPlayer player, BlockPos pos, BlockState state){
        player.connection.send(new ClientboundBlockUpdatePacket(pos, state));
    }
    @Override public void openControlMenu(ServerPlayer player, Screen screen, SimpleContainer container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        // Keep the client in its current screen until the open packet replaces it.
        if(player.containerMenu instanceof ControlMenu)player.doCloseContainer();
        player.openMenu(new SimpleMenuProvider((syncId, inv, p) -> new ControlMenu(syncId, inv, container, screen, onClick, onClose), Component.literal(screen.title)));
    }
    @Override public void closeScreen(ServerPlayer player){player.closeContainer();}
    @Override public Channel channel(ServerPlayer player){
        try{
            Connection conn = (Connection)CONNECTION.get(player.connection);
            return (Channel)CHANNEL.get(conn);
        }catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundBundlePacket){
            for(Object sub : ((ClientboundBundlePacket)value).subPackets())observePacket(sub, sink);
            return;
        }
        if(value instanceof ClientboundSystemChatPacket){
            ClientboundSystemChatPacket packet = (ClientboundSystemChatPacket)value;
            sink.message(new MessageObservation(packet.overlay(), packet.content().getString()));
            return;
        }
        if(value instanceof ClientboundSetActionBarTextPacket){
            ClientboundSetActionBarTextPacket packet = (ClientboundSetActionBarTextPacket)value;
            sink.message(new MessageObservation(true, packet.getText().getString()));
            return;
        }
        if(value instanceof ClientboundSoundPacket){
            ClientboundSoundPacket packet = (ClientboundSoundPacket)value;
            String soundName = MojangVersions.registries.soundId(packet.getSound().value());
            if(soundName.isEmpty())soundName = soundKeyFallback(packet);
            sink.sound(new SoundObservation(packet.getX(), packet.getY(), packet.getZ(), packet.getVolume(), packet.getPitch(), soundName, packet.getSource().name()));
            return;
        }
        if(value instanceof ClientboundLevelParticlesPacket){
            ClientboundLevelParticlesPacket packet = (ClientboundLevelParticlesPacket)value;
            observeParticle(packet, sink);
            return;
        }
        if(value instanceof ClientboundExplodePacket){
            observeExplosion((ClientboundExplodePacket)value, sink);
        }
    }
    protected String soundKeyFallback(ClientboundSoundPacket packet){
        return packet.getSound().unwrapKey().map(k -> k.location().toString()).orElse("");
    }
    protected void observeParticle(ClientboundLevelParticlesPacket packet, PacketSink sink){
        ParticleOptions particle = packet.getParticle();
        String description = MojangVersions.registries.particleId(particle.getType());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(particle instanceof DustParticleOptions){
            DustParticleOptions dust = (DustParticleOptions)particle;
            Vector3f color = dust.getColor();
            r = color.x(); g = color.y(); b = color.z(); size = dust.getScale();
        }else if(particle instanceof ItemParticleOption){
            ItemParticleOption item = (ItemParticleOption)particle;
            description += " "+MojangMaterials.name(item.getItem().getItem());
        }else if(particle instanceof BlockParticleOption){
            BlockParticleOption block = (BlockParticleOption)particle;
            description += " "+block.getState();
        }
        sink.particle(new ParticleObservation(packet.getX(), packet.getY(), packet.getZ(),
                packet.getXDist(), packet.getYDist(), packet.getZDist(), packet.getMaxSpeed(), packet.getCount(),
                description, r, g, b, size));
    }
    protected void observeExplosion(ClientboundExplodePacket packet, PacketSink sink){
        sink.explosion(new ExplosionObservation(packet.getX(), packet.getY(), packet.getZ(), packet.getToBlow().size()));
    }
    @Override public void setMayFly(ServerPlayer player, boolean mayFly, boolean flying){
        player.getAbilities().mayfly = mayFly;
        player.getAbilities().flying = flying;
        player.onUpdateAbilities();
    }
    @Override public void setArmorStandMarker(Entity entity, ServerLevel level, double x, double y, double z){
        ArmorStand stand = (ArmorStand)entity;
        stand.setInvisible(true);
        stand.setInvulnerable(true);
        stand.setNoGravity(true);
        CompoundTag nbt = new CompoundTag();
        stand.addAdditionalSaveData(nbt);
        nbt.putBoolean("Marker", true);
        nbt.putBoolean("Invisible", true);
        nbt.putBoolean("Invulnerable", true);
        nbt.putBoolean("NoGravity", true);
        stand.readAdditionalSaveData(nbt);
        stand.setPos(x, y, z);
    }
    @Override public boolean isArmorStandMarker(Entity stand){return ((ArmorStand)stand).isMarker();}
    @Override public Set<String> entityTags(Entity entity){return entity.getTags();}
    @Override public Entity spawnVillager(ServerLevel level, double x, double y, double z){
        EntityType<?> type = MojangVersions.registries.entityType("minecraft:villager");
        Mob target = (Mob)type.create(level);
        if(target==null)throw new IllegalStateException("Cannot spawn villager target");
        target.setPos(x, y, z);
        target.setNoAi(true);
        target.setHealth(20.0f);
        level.addFreshEntity(target);
        return target;
    }
    @Override public void sendSystemFeedback(CommandSourceStack source, String message){
        source.sendSystemMessage(Component.literal(message));
    }
    @Override public ServerPlayer commandPlayer(CommandSourceStack source){return source.getPlayer();}
    @Override public void applyFallingGravity(Entity entity){
        entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, -0.04, 0.0));
    }
    @Override public void checkInsideBlocks(Entity entity){
        // FallingBlockEntity in 1.20.2-1.21.1 does not require applyEffectsFromBlocks()
    }
    @Override public boolean entityOnClient(Entity entity){return entity.level().isClientSide;}
    protected static MenuType<ChestMenu> menuType(int size){
        switch(size){
            case 9:return MenuType.GENERIC_9x1;
            case 18:return MenuType.GENERIC_9x2;
            case 27:return MenuType.GENERIC_9x3;
            case 36:return MenuType.GENERIC_9x4;
            case 45:return MenuType.GENERIC_9x5;
            default:return MenuType.GENERIC_9x6;
        }
    }
    private static final class ControlMenu extends ChestMenu{
        private final Screen screen;
        private final BiConsumer<Integer, Screen.Click> onClick;
        private final Runnable onClose;
        ControlMenu(int syncId, Inventory inv, SimpleContainer container, Screen screen, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
            super(menuType(screen.size), syncId, inv, container, screen.size/9);
            this.screen = screen;
            this.onClick = onClick;
            this.onClose = onClose;
        }
        @Override public void clicked(int slotId, int button, ClickType clickType, Player player){
            if(slotId>=0 && slotId<screen.size && (clickType==ClickType.PICKUP||clickType==ClickType.QUICK_MOVE) && (button==0||button==1)){
                onClick.accept(slotId, Screen.Click.of(button==1, clickType==ClickType.QUICK_MOVE));
            }
        }
        @Override public ItemStack quickMoveStack(Player player, int index){return ItemStack.EMPTY;}
        @Override public void removed(Player player){
            super.removed(player);
            onClose.run();
        }
    }
}
