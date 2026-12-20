package com.thizthizzydizzy.treefeller.platform.forge.version.v1_12_2;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MarkerObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.TestOutputRecorder;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.WorldServer;
final class Forge112TestOutputRecorder implements TestOutputRecorder{
    private static final List<Forge112TestOutputRecorder> ACTIVE = new CopyOnWriteArrayList<>();
    private static final Field CHANNEL_FIELD = declaredField(NetworkManager.class, "field_150746_k");
    private static final Field CHAT_COMP = declaredField(SPacketChat.class, "field_148919_a");
    private static final Field CHAT_TYPE = declaredField(SPacketChat.class, "field_179842_b");
    private static final Field TITLE_TYPE = declaredField(SPacketTitle.class, "field_179812_a");
    private static final Field TITLE_COMP = declaredField(SPacketTitle.class, "field_179810_b");
    private static final Field PART_TYPE = declaredField(SPacketParticles.class, "field_179751_a");
    private static final Field PART_X = declaredField(SPacketParticles.class, "field_149234_b");
    private static final Field PART_Y = declaredField(SPacketParticles.class, "field_149235_c");
    private static final Field PART_Z = declaredField(SPacketParticles.class, "field_149232_d");
    private static final Field PART_DX = declaredField(SPacketParticles.class, "field_149233_e");
    private static final Field PART_DY = declaredField(SPacketParticles.class, "field_149230_f");
    private static final Field PART_DZ = declaredField(SPacketParticles.class, "field_149231_g");
    private static final Field PART_SPEED = declaredField(SPacketParticles.class, "field_149237_h");
    private static final Field PART_COUNT = declaredField(SPacketParticles.class, "field_149238_i");
    private static final Field PART_ARGS = declaredField(SPacketParticles.class, "field_179753_k");
    private static final Field SOUND_EVENT = declaredField(SPacketSoundEffect.class, "field_186979_a");
    private static final Field SOUND_CAT = declaredField(SPacketSoundEffect.class, "field_186980_b");
    private static final Field SOUND_X = declaredField(SPacketSoundEffect.class, "field_149217_b");
    private static final Field SOUND_Y = declaredField(SPacketSoundEffect.class, "field_149218_c");
    private static final Field SOUND_Z = declaredField(SPacketSoundEffect.class, "field_149215_d");
    private static final Field SOUND_VOL = declaredField(SPacketSoundEffect.class, "field_149216_e");
    private static final Field SOUND_PITCH = declaredField(SPacketSoundEffect.class, "field_149214_f");
    private static final Field EXP_X = declaredField(SPacketExplosion.class, "field_149158_a");
    private static final Field EXP_Y = declaredField(SPacketExplosion.class, "field_149156_b");
    private static final Field EXP_Z = declaredField(SPacketExplosion.class, "field_149157_c");
    private static final Field EXP_BLOCKS = declaredField(SPacketExplosion.class, "field_149155_e");
    private static Field declaredField(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    static Channel channelOf(EntityPlayerMP player){
        try{return (Channel)CHANNEL_FIELD.get(player.field_71135_a.field_147371_a);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    static void recordMarker(WorldServer world, EntityArmorStand stand, boolean permanent){
        for(Forge112TestOutputRecorder recorder : ACTIVE){
            if(recorder.world==world)recorder.trackedMarkers.put(stand.func_110124_au(), new TrackedMarker(stand, permanent));
        }
    }
    private static final class TrackedMarker{
        final EntityArmorStand stand;
        final boolean permanent;
        TrackedMarker(EntityArmorStand stand, boolean permanent){this.stand = stand; this.permanent = permanent;}
    }
    private final WorldServer world;
    private final Channel channel;
    private final String handlerName;
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    private final Map<UUID, TrackedMarker> trackedMarkers = new ConcurrentHashMap<>();
    Forge112TestOutputRecorder(EntityPlayerMP player){
        this.world = player.func_71121_q();
        this.channel = channelOf(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
        ACTIVE.add(this);
        if(channel!=null && channel.pipeline().get("packet_handler")!=null){
            channel.pipeline().addBefore("packet_handler", handlerName, new ChannelOutboundHandlerAdapter(){
                @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception{
                    observe(msg);
                    super.write(ctx, msg, promise);
                }
            });
        }
    }
    private void observe(Object value){
        try{
            if(value instanceof SPacketChat){
                ITextComponent comp = (ITextComponent)CHAT_COMP.get(value);
                Object type = CHAT_TYPE.get(value);
                boolean actionBar = type instanceof Byte ? ((Byte)type).byteValue()==2 : type!=null && "GAME_INFO".equals(type.toString());
                if(comp!=null)messages.add(new MessageObservation(actionBar, comp.func_150260_c()));
            }else if(value instanceof SPacketTitle){
                if(TITLE_TYPE.get(value)==SPacketTitle.Type.ACTIONBAR){
                    ITextComponent comp = (ITextComponent)TITLE_COMP.get(value);
                    if(comp!=null)messages.add(new MessageObservation(true, comp.func_150260_c()));
                }
            }else if(value instanceof SPacketParticles){
                EnumParticleTypes type = (EnumParticleTypes)PART_TYPE.get(value);
                if(type==null)return;
                double x = PART_X.getFloat(value), y = PART_Y.getFloat(value), z = PART_Z.getFloat(value);
                double dx = PART_DX.getFloat(value), dy = PART_DY.getFloat(value), dz = PART_DZ.getFloat(value);
                double speed = PART_SPEED.getFloat(value);
                int count = PART_COUNT.getInt(value);
                int[] args = (int[])PART_ARGS.get(value);
                double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
                String desc = "minecraft:"+type.func_179346_b();
                if(type==EnumParticleTypes.REDSTONE){
                    desc = "minecraft:dust";
                    r = dx; g = dy; b = dz; size = 1.0;
                }else if(type==EnumParticleTypes.ITEM_CRACK && args!=null && args.length>=1){
                    int meta = args.length>=2 ? args[1] : 0;
                    Item item = Item.func_150899_d(args[0]);
                    if(item!=null)desc = "minecraft:item "+Forge112Materials.name(new ItemStack(item, 1, meta));
                }else if((type==EnumParticleTypes.BLOCK_CRACK || type==EnumParticleTypes.BLOCK_DUST) && args!=null && args.length>=1){
                    IBlockState state = Block.func_176220_d(args[0]);
                    Block blk = state.func_177230_c();
                    int meta = blk.func_176201_c(state);
                    String blockDesc = Forge112Materials.name(blk, meta);
                    if(Forge112Materials.isLog(blk)){
                        int bits = meta & 12;
                        String axis = bits==4 ? "x" : bits==8 ? "z" : "y";
                        blockDesc += "[axis="+axis+"]";
                    }
                    desc = "minecraft:block "+blockDesc;
                }
                particles.add(new ParticleObservation(x, y, z, dx, dy, dz, speed, count, desc, r, g, b, size));
            }else if(value instanceof SPacketSoundEffect){
                SoundEvent sound = (SoundEvent)SOUND_EVENT.get(value);
                SoundCategory cat = (SoundCategory)SOUND_CAT.get(value);
                ResourceLocation key = sound==null ? null : SoundEvent.field_187505_a.func_177774_c(sound);
                String soundName = key==null ? "" : key.toString().replace(".note.", ".note_block.");
                sounds.add(new SoundObservation(
                        SOUND_X.getInt(value)/8.0, SOUND_Y.getInt(value)/8.0, SOUND_Z.getInt(value)/8.0,
                        SOUND_VOL.getFloat(value), SOUND_PITCH.getFloat(value),
                        soundName, cat==null ? "" : cat.name()));
            }else if(value instanceof SPacketExplosion){
                List<?> blocks = (List<?>)EXP_BLOCKS.get(value);
                explosions.add(new ExplosionObservation(EXP_X.getDouble(value), EXP_Y.getDouble(value), EXP_Z.getDouble(value), blocks==null ? 0 : blocks.size()));
            }
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
    }
    @Override public List<MessageObservation> messages(){return new ArrayList<>(messages);}
    @Override public List<ParticleObservation> particles(){return new ArrayList<>(particles);}
    @Override public List<SoundObservation> sounds(){return new ArrayList<>(sounds);}
    @Override public List<ExplosionObservation> explosions(){return new ArrayList<>(explosions);}
    @Override public List<MarkerObservation> markers(){
        List<MarkerObservation> result = new ArrayList<>();
        for(TrackedMarker entry : trackedMarkers.values()){
            EntityArmorStand stand = entry.stand;
            boolean alive = !stand.field_70128_L && stand.func_70089_S();
            Set<String> tags = stand.func_184216_O();
            result.add(new MarkerObservation(stand.field_70165_t, stand.field_70163_u, stand.field_70161_v,
                    entry.permanent, alive, stand.func_82150_aj(), stand.func_190530_aW(), !stand.func_189652_ae(),
                    stand.func_181026_s(), tags));
        }
        return result;
    }
    @Override public void close(){
        ACTIVE.remove(this);
        for(TrackedMarker entry : trackedMarkers.values()){
            if(!entry.stand.field_70128_L)entry.stand.func_70106_y();
        }
        trackedMarkers.clear();
        if(channel!=null && channel.pipeline().get(handlerName)!=null){
            channel.pipeline().remove(handlerName);
        }
    }
}
