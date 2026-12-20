package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.block.BlockState;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SChangeBlockPacket;
import net.minecraft.network.play.server.SChatPacket;
import net.minecraft.network.play.server.SExplosionPacket;
import net.minecraft.network.play.server.SPlaySoundEffectPacket;
import net.minecraft.network.play.server.SSpawnParticlePacket;
import net.minecraft.network.play.server.STitlePacket;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.FoodStats;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedPlayerOpsV1_16 implements SrgFlattenedPlayerOps{
    private static final Field EXHAUSTION = field(FoodStats.class, "field_75126_c");
    private static final Field SATURATION = field(FoodStats.class, "field_75125_b");
    private static final Field CHANNEL = field(NetworkManager.class, "field_150746_k");
    private static final Field CHAT_COMP = field(SChatPacket.class, "field_148919_a");
    private static final Field TITLE_TYPE = field(STitlePacket.class, "field_179812_a");
    private static final Field TITLE_COMP = field(STitlePacket.class, "field_179810_b");
    private static final Field SOUND_EVENT = field(SPlaySoundEffectPacket.class, "field_186979_a");
    private static final Field SOUND_CAT = field(SPlaySoundEffectPacket.class, "field_186980_b");
    private static final Field SOUND_X = field(SPlaySoundEffectPacket.class, "field_149217_b");
    private static final Field SOUND_Y = field(SPlaySoundEffectPacket.class, "field_149218_c");
    private static final Field SOUND_Z = field(SPlaySoundEffectPacket.class, "field_149215_d");
    private static final Field SOUND_VOL = field(SPlaySoundEffectPacket.class, "field_149216_e");
    private static final Field SOUND_PITCH = field(SPlaySoundEffectPacket.class, "field_149214_f");
    private static final Field PART_X = field(SSpawnParticlePacket.class, "field_149234_b");
    private static final Field PART_Y = field(SSpawnParticlePacket.class, "field_149235_c");
    private static final Field PART_Z = field(SSpawnParticlePacket.class, "field_149232_d");
    private static final Field PART_OX = field(SSpawnParticlePacket.class, "field_149233_e");
    private static final Field PART_OY = field(SSpawnParticlePacket.class, "field_149230_f");
    private static final Field PART_OZ = field(SSpawnParticlePacket.class, "field_149231_g");
    private static final Field PART_SPEED = field(SSpawnParticlePacket.class, "field_149237_h");
    private static final Field PART_COUNT = field(SSpawnParticlePacket.class, "field_149238_i");
    private static final Field PART_DATA = field(SSpawnParticlePacket.class, "field_197700_j");
    private static final Field DUST_R = field(RedstoneParticleData.class, "field_197566_c");
    private static final Field DUST_G = field(RedstoneParticleData.class, "field_197567_d");
    private static final Field DUST_B = field(RedstoneParticleData.class, "field_197568_e");
    private static final Field DUST_SIZE = field(RedstoneParticleData.class, "field_197569_f");
    private static final Field ITEM_PART_STACK = field(ItemParticleData.class, "field_197559_c");
    private static final Field BLOCK_PART_STATE = field(BlockParticleData.class, "field_197587_c");
    private static final Field EXP_X = field(SExplosionPacket.class, "field_149158_a");
    private static final Field EXP_Y = field(SExplosionPacket.class, "field_149156_b");
    private static final Field EXP_Z = field(SExplosionPacket.class, "field_149157_c");
    private static final Field EXP_BLOCKS = field(SExplosionPacket.class, "field_149155_e");
    protected static Field field(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    @Override public void sendMessage(ServerPlayerEntity player, String message, boolean actionBar){
        player.func_146105_b(new StringTextComponent(message), actionBar);
    }
    @Override public GameType gameMode(ServerPlayerEntity player){return player.field_71134_c.func_73081_b();}
    @Override public void setGameMode(ServerPlayerEntity player, GameType mode){player.func_71033_a(mode);}
    @Override public double getFallDistance(Entity entity){return entity.field_70143_R;}
    @Override public void setFallDistance(Entity entity, double distance){entity.field_70143_R = (float)distance;}
    @Override public void damageEntity(ServerWorld level, LivingEntity target, float damage){
        target.func_70097_a(DamageSource.field_76377_j, damage);
    }
    @Override public void damageFalling(ServerWorld level, Entity source, LivingEntity target, float damage){
        target.func_70097_a(DamageSource.field_188407_q, damage);
    }
    @Override public void setExhaustion(ServerPlayerEntity player, float exhaustion){
        try{EXHAUSTION.setFloat(player.func_71024_bL(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(ServerPlayerEntity player){
        try{return EXHAUSTION.getFloat(player.func_71024_bL());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public boolean isOperator(MinecraftServer server, ServerPlayerEntity player){
        return server.func_184103_al().func_152596_g(player.func_146103_bH());
    }
    @Override public ServerWorld playerWorld(ServerPlayerEntity player){return player.func_71121_q();}
    @Override public void sendBlockChange(ServerPlayerEntity player, BlockPos pos, BlockState state){
        player.field_71135_a.func_147359_a(new SChangeBlockPacket(pos, state));
    }
    @Override public void openControlMenu(ServerPlayerEntity player, Screen screen, Inventory container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        player.func_213829_a(new SimpleNamedContainerProvider((syncId, inv, p) -> new ControlMenu(syncId, inv, container, screen, onClick, onClose), new StringTextComponent(screen.title)));
    }
    @Override public void closeScreen(ServerPlayerEntity player){player.func_71053_j();}
    @Override public Channel channel(ServerPlayerEntity player){
        try{return (Channel)CHANNEL.get(player.field_71135_a.field_147371_a);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void observePacket(Object value, PacketSink sink){
        try{
            if(value instanceof SChatPacket){
                SChatPacket p = (SChatPacket)value;
                ITextComponent comp = (ITextComponent)CHAT_COMP.get(p);
                if(comp!=null)sink.message(new MessageObservation(p.func_192590_c()==ChatType.GAME_INFO, comp.getString()));
                return;
            }
            if(value instanceof STitlePacket){
                STitlePacket p = (STitlePacket)value;
                if(TITLE_TYPE.get(p)==STitlePacket.Type.ACTIONBAR){
                    ITextComponent comp = (ITextComponent)TITLE_COMP.get(p);
                    if(comp!=null)sink.message(new MessageObservation(true, comp.getString()));
                }
                return;
            }
            if(value instanceof SPlaySoundEffectPacket){
                SPlaySoundEffectPacket p = (SPlaySoundEffectPacket)value;
                SoundEvent sound = (SoundEvent)SOUND_EVENT.get(p);
                SoundCategory cat = (SoundCategory)SOUND_CAT.get(p);
                String soundName = sound==null ? "" : SrgFlattenedVersions.registries.soundId(sound);
                sink.sound(new SoundObservation(
                        SOUND_X.getInt(p)/8.0, SOUND_Y.getInt(p)/8.0, SOUND_Z.getInt(p)/8.0,
                        SOUND_VOL.getFloat(p), SOUND_PITCH.getFloat(p),
                        soundName, cat==null ? "" : cat.name()));
                return;
            }
            if(value instanceof SSpawnParticlePacket){
                observeParticle((SSpawnParticlePacket)value, sink);
                return;
            }
            if(value instanceof SExplosionPacket){
                SExplosionPacket p = (SExplosionPacket)value;
                List<?> blocks = (List<?>)EXP_BLOCKS.get(p);
                sink.explosion(new ExplosionObservation(EXP_X.getDouble(p), EXP_Y.getDouble(p), EXP_Z.getDouble(p), blocks==null ? 0 : blocks.size()));
            }
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
    }
    protected void observeParticle(SSpawnParticlePacket packet, PacketSink sink) throws IllegalAccessException{
        IParticleData data = (IParticleData)PART_DATA.get(packet);
        if(data==null)return;
        String description = SrgFlattenedVersions.registries.particleId(data.func_197554_b());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(data instanceof RedstoneParticleData){
            r = DUST_R.getFloat(data); g = DUST_G.getFloat(data); b = DUST_B.getFloat(data); size = DUST_SIZE.getFloat(data);
        }else if(data instanceof ItemParticleData){
            ItemStack stack = (ItemStack)ITEM_PART_STACK.get(data);
            description += " "+SrgFlattenedMaterials.name(stack.func_77973_b());
        }else if(data instanceof BlockParticleData){
            BlockState state = (BlockState)BLOCK_PART_STATE.get(data);
            description += " "+state;
        }
        sink.particle(new ParticleObservation(
                PART_X.getDouble(packet), PART_Y.getDouble(packet), PART_Z.getDouble(packet),
                PART_OX.getFloat(packet), PART_OY.getFloat(packet), PART_OZ.getFloat(packet),
                PART_SPEED.getFloat(packet), PART_COUNT.getInt(packet),
                description, r, g, b, size));
    }
    @Override public void setMayFly(ServerPlayerEntity player, boolean mayFly, boolean flying){
        player.field_71075_bZ.field_75101_c = mayFly;
        player.field_71075_bZ.field_75100_b = flying;
        player.func_71016_p();
    }
    @Override public void setArmorStandMarker(Entity entity, ServerWorld level, double x, double y, double z){
        ArmorStandEntity stand = (ArmorStandEntity)entity;
        stand.func_82142_c(true);
        stand.func_184224_h(true);
        stand.func_189654_d(true);
        CompoundNBT nbt = new CompoundNBT();
        stand.func_189511_e(nbt);
        nbt.func_74757_a("Marker", true);
        nbt.func_74757_a("Invisible", true);
        nbt.func_74757_a("Invulnerable", true);
        nbt.func_74757_a("NoGravity", true);
        stand.func_70020_e(nbt);
        stand.func_70107_b(x, y, z);
    }
    @Override public boolean isArmorStandMarker(Entity stand){return ((ArmorStandEntity)stand).func_181026_s();}
    @Override public Set<String> entityTags(Entity entity){return entity.func_184216_O();}
    @Override public Entity spawnVillager(ServerWorld level, double x, double y, double z){
        EntityType<?> type = SrgFlattenedVersions.registries.entityType("minecraft:villager");
        MobEntity target = (MobEntity)type.func_200721_a(level);
        if(target==null)throw new IllegalStateException("Cannot spawn villager target");
        target.func_70107_b(x, y, z);
        target.func_94061_f(true);
        target.func_70606_j(20.0f);
        level.func_217376_c(target);
        return target;
    }
    @Override public void sendSystemFeedback(CommandSource source, String message){
        source.func_197030_a(new StringTextComponent(message), false);
    }
    @Override public ServerPlayerEntity commandPlayer(CommandSource source){
        try{return source.func_197035_h();}
        catch(CommandSyntaxException ex){return null;}
    }
    @Override public void applyFallingGravity(Entity entity){
        entity.func_213317_d(entity.func_213322_ci().func_72441_c(0.0, -0.04, 0.0));
    }
    @Override public void moveEntitySelf(Entity entity){
        entity.func_213315_a(MoverType.SELF, entity.func_213322_ci());
    }
    @Override public double[] getVelocity(Entity entity){
        Vector3d v = entity.func_213322_ci();
        return new double[]{v.field_72450_a, v.field_72448_b, v.field_72449_c};
    }
    @Override public void setVelocity(Entity entity, double x, double y, double z){
        entity.func_213317_d(new Vector3d(x, y, z));
    }
    @Override public double entityX(Entity entity){return entity.func_226277_ct_();}
    @Override public double entityY(Entity entity){return entity.func_226278_cu_();}
    @Override public double entityZ(Entity entity){return entity.func_226281_cx_();}
    @Override public BlockPos entityBlockPos(Entity entity){return entity.func_233580_cy_();}
    @Override public boolean isEntityRemoved(Entity entity){return entity.field_70128_L;}
    @Override public World entityLevel(Entity entity){return entity.field_70170_p;}
    @Override public boolean entityOnClient(Entity entity){return entity.field_70170_p.field_72995_K;}
    @Override public boolean isSneaking(ServerPlayerEntity player){return player.func_225608_bj_();}
    @Override public void setSneaking(ServerPlayerEntity player, boolean sneaking){player.func_226284_e_(sneaking);}
    @Override public boolean isOnGround(Entity entity){return entity.func_233570_aj_();}
    @Override public UUID entityUuid(Entity entity){return entity.func_110124_au();}
    @Override public AxisAlignedBB entityBox(Entity entity){return entity.func_174813_aQ();}
    @Override public void setSaturation(ServerPlayerEntity player, float saturation){
        try{SATURATION.setFloat(player.func_71024_bL(), saturation);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    protected static ContainerType<ChestContainer> menuType(int size){
        switch(size){
            case 9:return ContainerType.field_221507_a;
            case 18:return ContainerType.field_221508_b;
            case 27:return ContainerType.field_221509_c;
            case 36:return ContainerType.field_221510_d;
            case 45:return ContainerType.field_221511_e;
            default:return ContainerType.field_221512_f;
        }
    }
    private static final class ControlMenu extends ChestContainer{
        private final Screen screen;
        private final BiConsumer<Integer, Screen.Click> onClick;
        private final Runnable onClose;
        ControlMenu(int syncId, PlayerInventory inv, Inventory container, Screen screen, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
            super(menuType(screen.size), syncId, inv, container, screen.size/9);
            this.screen = screen;
            this.onClick = onClick;
            this.onClose = onClose;
        }
        @Override public ItemStack func_184996_a(int slotId, int button, ClickType clickType, PlayerEntity player){
            if(slotId>=0 && slotId<screen.size && (clickType==ClickType.PICKUP||clickType==ClickType.QUICK_MOVE) && (button==0||button==1)){
                onClick.accept(slotId, Screen.Click.of(button==1, clickType==ClickType.QUICK_MOVE));
            }
            return ItemStack.field_190927_a;
        }
        @Override public ItemStack func_82846_b(PlayerEntity player, int index){return ItemStack.field_190927_a;}
        @Override public void func_75134_a(PlayerEntity player){
            super.func_75134_a(player);
            onClose.run();
        }
    }
}
