package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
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
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.block.Block;
import net.minecraft.util.IChatComponent;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.entity.player.EntityPlayerMP;
final class Forge17TestOutputRecorder implements TestOutputRecorder{
    private static final Field CHANNEL_FIELD = declaredField(NetworkManager.class, "field_150746_k");
    private static final Field CHAT_COMP = declaredField(S02PacketChat.class, "field_148919_a");
    private static final Field PART_NAME = declaredField(S2APacketParticles.class, "field_149236_a");
    private static final Field PART_X = declaredField(S2APacketParticles.class, "field_149234_b");
    private static final Field PART_Y = declaredField(S2APacketParticles.class, "field_149235_c");
    private static final Field PART_Z = declaredField(S2APacketParticles.class, "field_149232_d");
    private static final Field PART_DX = declaredField(S2APacketParticles.class, "field_149233_e");
    private static final Field PART_DY = declaredField(S2APacketParticles.class, "field_149230_f");
    private static final Field PART_DZ = declaredField(S2APacketParticles.class, "field_149231_g");
    private static final Field PART_SPEED = declaredField(S2APacketParticles.class, "field_149237_h");
    private static final Field PART_COUNT = declaredField(S2APacketParticles.class, "field_149238_i");
    private static final Field SOUND_NAME = declaredField(S29PacketSoundEffect.class, "field_149219_a");
    private static final Field SOUND_X = declaredField(S29PacketSoundEffect.class, "field_149217_b");
    private static final Field SOUND_Y = declaredField(S29PacketSoundEffect.class, "field_149218_c");
    private static final Field SOUND_Z = declaredField(S29PacketSoundEffect.class, "field_149215_d");
    private static final Field SOUND_VOL = declaredField(S29PacketSoundEffect.class, "field_149216_e");
    private static final Field SOUND_PITCH = declaredField(S29PacketSoundEffect.class, "field_149214_f");
    private static final Field EXP_X = declaredField(S27PacketExplosion.class, "field_149158_a");
    private static final Field EXP_Y = declaredField(S27PacketExplosion.class, "field_149156_b");
    private static final Field EXP_Z = declaredField(S27PacketExplosion.class, "field_149157_c");
    private static final Field EXP_BLOCKS = declaredField(S27PacketExplosion.class, "field_149155_e");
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
    private final Channel channel;
    private final String handlerName;
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    Forge17TestOutputRecorder(EntityPlayerMP player){
        this.channel = channelOf(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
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
            if(value instanceof S02PacketChat){
                IChatComponent comp = (IChatComponent)CHAT_COMP.get(value);
                if(comp!=null)messages.add(new MessageObservation(false, comp.func_150260_c()));
            }else if(value instanceof S2APacketParticles){
                String name = (String)PART_NAME.get(value);
                double x = PART_X.getFloat(value), y = PART_Y.getFloat(value), z = PART_Z.getFloat(value);
                double dx = PART_DX.getFloat(value), dy = PART_DY.getFloat(value), dz = PART_DZ.getFloat(value);
                double speed = PART_SPEED.getFloat(value);
                int count = PART_COUNT.getInt(value);
                double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
                String desc = "minecraft:"+name;
                if("reddust".equals(name)){
                    desc = "minecraft:dust";
                    r = dx; g = dy; b = dz; size = 1.0;
                }else if(name!=null && name.startsWith("iconcrack_")){
                    String[] parts = name.split("_");
                    if(parts.length>=2){
                        try{
                            int id = Integer.parseInt(parts[1]);
                            int meta = parts.length>=3 ? Integer.parseInt(parts[2]) : 0;
                            Object itemObj = Item.field_150901_e.func_148754_a(id);
                            if(itemObj instanceof Item){
                                desc = "minecraft:item "+Forge17Materials.name(new ItemStack((Item)itemObj, 1, meta));
                            }
                        }catch(NumberFormatException ignored){}
                    }
                }else if(name!=null && name.startsWith("blockcrack_")){
                    String[] parts = name.split("_");
                    if(parts.length>=2){
                        try{
                            int id = Integer.parseInt(parts[1]);
                            int meta = parts.length>=3 ? Integer.parseInt(parts[2]) : 0;
                            Object blockObj = Block.field_149771_c.func_148754_a(id);
                            if(blockObj instanceof Block){
                                Block blk = (Block)blockObj;
                                String blockDesc = Forge17Materials.name(blk, meta);
                                if(Forge17Materials.isLog(blk)){
                                    int bits = meta & 12;
                                    String axis = bits==4 ? "x" : bits==8 ? "z" : "y";
                                    blockDesc += "[axis="+axis+"]";
                                }
                                desc = "minecraft:block "+blockDesc;
                            }
                        }catch(NumberFormatException ignored){}
                    }
                }
                particles.add(new ParticleObservation(x, y, z, dx, dy, dz, speed, count, desc, r, g, b, size));
            }else if(value instanceof S29PacketSoundEffect){
                String name = (String)SOUND_NAME.get(value);
                double x = SOUND_X.getInt(value)/8.0, y = SOUND_Y.getInt(value)/8.0, z = SOUND_Z.getInt(value)/8.0;
                float vol = SOUND_VOL.getFloat(value);
                float rawPitch = SOUND_PITCH.getInt(value)/63.0f;
                float snapped = Math.round(rawPitch*20.0f)/20.0f;
                float pitch = Math.abs(rawPitch-snapped)<(1.0f/63.0f) ? snapped : rawPitch;
                sounds.add(new SoundObservation(x, y, z, vol, pitch, Forge17Effects.canonicalSound(name), "BLOCKS"));
            }else if(value instanceof S27PacketExplosion){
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
    @Override public List<MarkerObservation> markers(){return Collections.emptyList();}
    @Override public void close(){
        if(channel!=null && channel.pipeline().get(handlerName)!=null){
            channel.pipeline().remove(handlerName);
        }
    }
}
