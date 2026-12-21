package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.UUID;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
public class SrgModernPlayerOpsV1_20_2 implements SrgModernPlayerOps{
    private static final Field EXHAUSTION = field(FoodData.class, "f_38698_");
    private static final Field CHANNEL = field(Connection.class, "f_129468_");
    private static Field connectionField;
    protected static Field field(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    protected Component literal(String text){return Component.m_237113_(text);}
    @Override public void sendMessage(ServerPlayer player, String message, boolean actionBar){
        player.m_240418_(literal(message), actionBar);
    }
    @Override public GameType gameMode(ServerPlayer player){return player.f_8941_.m_9290_();}
    @Override public void setGameMode(ServerPlayer player, GameType mode){player.m_143403_(mode);}
    @Override public double getFallDistance(Entity entity){return entity.f_19789_;}
    @Override public void setFallDistance(Entity entity, double distance){entity.f_19789_ = (float)distance;}
    @Override public void damageEntity(ServerLevel level, LivingEntity target, float damage){
        target.m_6469_(level.m_269111_().m_269264_(), damage);
    }
    @Override public void damageFalling(ServerLevel level, Entity source, LivingEntity target, float damage){
        target.m_6469_(level.m_269111_().m_269564_(source), damage);
    }
    @Override public void setExhaustion(ServerPlayer player, float exhaustion){
        try{EXHAUSTION.setFloat(player.m_36324_(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(ServerPlayer player){
        try{return EXHAUSTION.getFloat(player.m_36324_());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public boolean isOperator(MinecraftServer server, ServerPlayer player){
        return server.m_6846_().m_11303_(player.m_36316_());
    }
    @Override public ServerLevel playerWorld(ServerPlayer player){return player.m_284548_();}
    @Override public void sendBlockChange(ServerPlayer player, BlockPos pos, BlockState state){
        player.f_8906_.m_141995_(new ClientboundBlockUpdatePacket(pos, state));
    }
    @Override public void openControlMenu(ServerPlayer player, Screen screen, SimpleContainer container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        // Keep the client in its current screen until the open packet replaces it.
        if(player.f_36096_ instanceof ControlMenu)player.m_9230_();
        player.m_5893_(new SimpleMenuProvider((syncId, inv, p) -> new ControlMenu(syncId, inv, container, screen, onClick, onClose), literal(screen.title)));
    }
    @Override public void closeScreen(ServerPlayer player){player.m_6915_();}
    protected Connection connection(ServerPlayer player) throws IllegalAccessException{
        if(connectionField==null)connectionField = field(ServerCommonPacketListenerImpl.class, "f_291338_");
        return (Connection)connectionField.get(player.f_8906_);
    }
    @Override public Channel channel(ServerPlayer player){
        try{
            return (Channel)CHANNEL.get(connection(player));
        }catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundBundlePacket){
            for(Object sub : ((ClientboundBundlePacket)value).m_264216_())observePacket(sub, sink);
            return;
        }
        if(value instanceof ClientboundSystemChatPacket){
            ClientboundSystemChatPacket packet = (ClientboundSystemChatPacket)value;
            sink.message(new MessageObservation(packet.f_240374_(), packet.f_237849_().getString()));
            return;
        }
        if(value instanceof ClientboundSetActionBarTextPacket){
            ClientboundSetActionBarTextPacket packet = (ClientboundSetActionBarTextPacket)value;
            sink.message(new MessageObservation(true, packet.m_179210_().getString()));
            return;
        }
        if(value instanceof ClientboundSoundPacket){
            ClientboundSoundPacket packet = (ClientboundSoundPacket)value;
            String soundName = SrgModernVersions.registries.soundId(packet.m_263229_().m_203334_());
            if(soundName.isEmpty())soundName = soundKeyFallback(packet);
            sink.sound(new SoundObservation(packet.m_133459_(), packet.m_133460_(), packet.m_133461_(), packet.m_133462_(), packet.m_133463_(), soundName, packet.m_133458_().name()));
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
        return packet.m_263229_().m_203543_().map(k -> k.m_135782_().toString()).orElse("");
    }
    protected void observeParticle(ClientboundLevelParticlesPacket packet, PacketSink sink){
        ParticleOptions particle = packet.m_132322_();
        String description = SrgModernVersions.registries.particleId(particle.m_6012_());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(particle instanceof DustParticleOptions){
            DustParticleOptions dust = (DustParticleOptions)particle;
            Vector3f color = dust.m_252837_();
            r = color.x(); g = color.y(); b = color.z(); size = dust.m_175813_();
        }else if(particle instanceof ItemParticleOption){
            ItemParticleOption item = (ItemParticleOption)particle;
            description += " "+SrgModernMaterials.name(item.m_123718_().m_41720_());
        }else if(particle instanceof BlockParticleOption){
            BlockParticleOption block = (BlockParticleOption)particle;
            description += " "+block.m_123642_();
        }
        sink.particle(new ParticleObservation(packet.m_132314_(), packet.m_132315_(), packet.m_132316_(),
                packet.m_132317_(), packet.m_132318_(), packet.m_132319_(), packet.m_132320_(), packet.m_132321_(),
                description, r, g, b, size));
    }
    protected void observeExplosion(ClientboundExplodePacket packet, PacketSink sink){
        sink.explosion(new ExplosionObservation(packet.m_132132_(), packet.m_132133_(), packet.m_132134_(), packet.m_132136_().size()));
    }
    @Override public void setMayFly(ServerPlayer player, boolean mayFly, boolean flying){
        player.m_150110_().f_35936_ = mayFly;
        player.m_150110_().f_35935_ = flying;
        player.m_6885_();
    }
    @Override public void setArmorStandMarker(Entity entity, ServerLevel level, double x, double y, double z){
        ArmorStand stand = (ArmorStand)entity;
        stand.m_6842_(true);
        stand.m_20331_(true);
        stand.m_20242_(true);
        CompoundTag nbt = new CompoundTag();
        stand.m_7380_(nbt);
        nbt.m_128379_("Marker", true);
        nbt.m_128379_("Invisible", true);
        nbt.m_128379_("Invulnerable", true);
        nbt.m_128379_("NoGravity", true);
        stand.m_7378_(nbt);
        stand.m_6034_(x, y, z);
    }
    @Override public boolean isArmorStandMarker(Entity stand){return ((ArmorStand)stand).m_31677_();}
    @Override public Set<String> entityTags(Entity entity){return entity.m_19880_();}
    @Override public Entity spawnVillager(ServerLevel level, double x, double y, double z){
        EntityType<?> type = SrgModernVersions.registries.entityType("minecraft:villager");
        Mob target = (Mob)type.m_20615_(level);
        if(target==null)throw new IllegalStateException("Cannot spawn villager target");
        target.m_6034_(x, y, z);
        target.m_21557_(true);
        target.m_21153_(20.0f);
        level.m_7967_(target);
        return target;
    }
    @Override public void sendSystemFeedback(CommandSourceStack source, String message){
        source.m_243053_(literal(message));
    }
    @Override public ServerPlayer commandPlayer(CommandSourceStack source){return source.m_230896_();}
    @Override public void applyFallingGravity(Entity entity){
        entity.m_20256_(entity.m_20184_().m_82520_(0.0, -0.04, 0.0));
    }
    @Override public void checkInsideBlocks(Entity entity){
        // FallingBlockEntity in 1.20.2-1.21.1 does not require applyEffectsFromBlocks()
    }
    @Override public boolean entityOnClient(Entity entity){return entityLevel(entity).f_46443_;}
    @Override public UUID entityUuid(Entity entity){return entity.m_20148_();}
    @Override public AABB entityBox(Entity entity){return entity.m_20191_();}
    @Override public BlockPos entityBlockPos(Entity entity){return entity.m_20183_();}
    @Override public boolean isEntityRemoved(Entity entity){return entity.m_213877_();}
    @Override public Level entityLevel(Entity entity){return entity.m_9236_();}
    protected static MenuType<ChestMenu> menuType(int size){
        switch(size){
            case 9:return MenuType.f_39957_;
            case 18:return MenuType.f_39958_;
            case 27:return MenuType.f_39959_;
            case 36:return MenuType.f_39960_;
            case 45:return MenuType.f_39961_;
            default:return MenuType.f_39962_;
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
        @Override public void m_150399_(int slotId, int button, ClickType clickType, Player player){
            if(slotId>=0 && slotId<screen.size && (clickType==ClickType.PICKUP||clickType==ClickType.QUICK_MOVE) && (button==0||button==1)){
                onClick.accept(slotId, Screen.Click.of(button==1, clickType==ClickType.QUICK_MOVE));
            }
        }
        @Override public ItemStack m_7648_(Player player, int index){return ItemStack.f_41583_;}
        @Override public void m_6877_(Player player){
            super.m_6877_(player);
            onClose.run();
        }
    }
}
