package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19.IntermediaryPlayerOpsV1_19_1;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import net.minecraft.class_1799;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2535;
import net.minecraft.class_2680;
import net.minecraft.class_2767;
import net.minecraft.class_3222;
import net.minecraft.class_3244;
import net.minecraft.class_3414;
import org.joml.Vector3f;
public class IntermediaryPlayerOpsV1_19_3 extends IntermediaryPlayerOpsV1_19_1{
    private static final Field BLOCK_STATE_FIELD = declaredField(class_2388.class, "field_11182");
    private static final Field ITEM_STACK_FIELD = declaredField(class_2392.class, "field_11190");
    private static final Field PLAY_CONNECTION = declaredField(class_3244.class, "field_14127");
    private static final Field PLAY_CHANNEL = declaredField(class_2535.class, "field_11651");
    @Override public Channel channel(class_3222 player){
        class_2535 conn = (class_2535)getField(PLAY_CONNECTION, player.field_13987);
        return (Channel)getField(PLAY_CHANNEL, conn);
    }
    @Override protected void observeSoundPacket(Object value, PacketSink sink){
        class_2767 packet = (class_2767)value;
        class_3414 sound = packet.method_11894().comp_349();
        String name = IntermediaryVersions.registries.soundId(sound);
        if(name.isEmpty())name = packet.method_11894().method_40230().map(k -> k.method_29177().toString()).orElse("");
        sink.sound(new SoundObservation(packet.method_11890(), packet.method_11889(), packet.method_11893(),
                packet.method_11891(), packet.method_11892(), name, packet.method_11888().name()));
    }
    @Override protected void observeParticleEffect(double x, double y, double z, double dx, double dy, double dz, double speed, int count, class_2394 effect, PacketSink sink){
        String desc = IntermediaryVersions.registries.particleId(effect.method_10295());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(effect instanceof class_2390){
            class_2390 dust = (class_2390)effect;
            Vector3f color = dust.method_33119();
            r = color.x(); g = color.y(); b = color.z(); size = dust.method_33120();
        }else if(effect instanceof class_2392 && ITEM_STACK_FIELD!=null){
            class_1799 stack = (class_1799)getField(ITEM_STACK_FIELD, effect);
            if(stack!=null)desc += " "+IntermediaryVersions.registries.itemId(stack.method_7909());
        }else if(effect instanceof class_2388 && BLOCK_STATE_FIELD!=null){
            class_2680 state = (class_2680)getField(BLOCK_STATE_FIELD, effect);
            if(state!=null)desc += " "+state;
        }
        sink.particle(new ParticleObservation(x, y, z, dx, dy, dz, speed, count, desc, r, g, b, size));
    }
}
