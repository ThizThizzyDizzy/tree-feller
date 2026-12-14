package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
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
import net.minecraft.class_1069;
import net.minecraft.class_1071;
import net.minecraft.class_1957;
import net.minecraft.class_197;
import net.minecraft.class_1982;
import net.minecraft.class_2007;
import net.minecraft.class_2018;
import net.minecraft.class_2023;
import net.minecraft.class_2024;
import net.minecraft.class_798;
final class FabricTestOutputRecorderV1_7_10 implements TestOutputRecorder{
    private static final Field CHANNEL_FIELD = declaredField(class_1957.class, "field_8430");
    private static final Field CHAT_COMP = declaredField(class_2007.class, "field_8594");
    private static final Field PART_NAME = declaredField(class_2023.class, "field_8657");
    private static final Field PART_X = declaredField(class_2023.class, "field_8658");
    private static final Field PART_Y = declaredField(class_2023.class, "field_8659");
    private static final Field PART_Z = declaredField(class_2023.class, "field_8660");
    private static final Field PART_DX = declaredField(class_2023.class, "field_8661");
    private static final Field PART_DY = declaredField(class_2023.class, "field_8662");
    private static final Field PART_DZ = declaredField(class_2023.class, "field_8663");
    private static final Field PART_SPEED = declaredField(class_2023.class, "field_8664");
    private static final Field PART_COUNT = declaredField(class_2023.class, "field_8665");
    private static final Field SOUND_NAME = declaredField(class_2024.class, "field_8666");
    private static final Field SOUND_X = declaredField(class_2024.class, "field_8667");
    private static final Field SOUND_Y = declaredField(class_2024.class, "field_8668");
    private static final Field SOUND_Z = declaredField(class_2024.class, "field_8669");
    private static final Field SOUND_VOL = declaredField(class_2024.class, "field_8670");
    private static final Field SOUND_PITCH = declaredField(class_2024.class, "field_8671");
    private static final Field EXP_X = declaredField(class_2018.class, "field_8623");
    private static final Field EXP_Y = declaredField(class_2018.class, "field_8624");
    private static final Field EXP_Z = declaredField(class_2018.class, "field_8625");
    private static final Field EXP_BLOCKS = declaredField(class_2018.class, "field_8627");
    private static Field declaredField(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    static Channel channelOf(class_798 player){
        try{return (Channel)CHANNEL_FIELD.get(player.field_2823.method_8167());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    private final Channel channel;
    private final String handlerName;
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    FabricTestOutputRecorderV1_7_10(class_798 player){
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
            if(value instanceof class_2007){
                class_1982 comp = (class_1982)CHAT_COMP.get(value);
                if(comp!=null)messages.add(new MessageObservation(false, comp.method_7471()));
            }else if(value instanceof class_2023){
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
                            Object itemObj = class_1069.field_6973.method_7326(id);
                            if(itemObj instanceof class_1069){
                                desc = "minecraft:item "+FabricMaterialsV1_7_10.name(new class_1071((class_1069)itemObj, 1, meta));
                            }
                        }catch(NumberFormatException ignored){}
                    }
                }else if(name!=null && name.startsWith("blockcrack_")){
                    String[] parts = name.split("_");
                    if(parts.length>=2){
                        try{
                            int id = Integer.parseInt(parts[1]);
                            int meta = parts.length>=3 ? Integer.parseInt(parts[2]) : 0;
                            Object blockObj = class_197.field_7260.method_7326(id);
                            if(blockObj instanceof class_197){
                                class_197 blk = (class_197)blockObj;
                                String blockDesc = FabricMaterialsV1_7_10.name(blk, meta);
                                if(FabricMaterialsV1_7_10.isLog(blk)){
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
            }else if(value instanceof class_2024){
                String name = (String)SOUND_NAME.get(value);
                double x = SOUND_X.getInt(value)/8.0, y = SOUND_Y.getInt(value)/8.0, z = SOUND_Z.getInt(value)/8.0;
                float vol = SOUND_VOL.getFloat(value);
                float rawPitch = SOUND_PITCH.getInt(value)/63.0f;
                float snapped = Math.round(rawPitch*20.0f)/20.0f;
                float pitch = Math.abs(rawPitch-snapped)<(1.0f/63.0f) ? snapped : rawPitch;
                sounds.add(new SoundObservation(x, y, z, vol, pitch, FabricEffectsV1_7_10.canonicalSound(name), "BLOCKS"));
            }else if(value instanceof class_2018){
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
