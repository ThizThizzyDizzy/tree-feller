package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_5;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_2.IntermediaryPlayerOpsV1_20_2;
import java.lang.reflect.Field;
import net.minecraft.class_1799;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2680;
import net.minecraft.class_5894;
import org.joml.Vector3f;
public class IntermediaryPlayerOpsV1_20_5 extends IntermediaryPlayerOpsV1_20_2{
    private static final Field BLOCK_STATE_FIELD = declaredField(class_2388.class, "field_11182");
    private static final Field ITEM_STACK_FIELD = declaredField(class_2392.class, "field_11190");
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof class_5894){
            sink.message(new MessageObservation(true, ((class_5894)value).comp_2279().getString()));
            return;
        }
        super.observePacket(value, sink);
    }
    @Override protected void observeParticleEffect(double x, double y, double z, double dx, double dy, double dz, double speed, int count, class_2394 effect, PacketSink sink){
        String desc = IntermediaryVersions.registries.particleId(effect.method_10295());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(effect instanceof class_2390){
            class_2390 dust = (class_2390)effect;
            Vector3f color = dust.method_59843();
            r = color.x(); g = color.y(); b = color.z(); size = dust.method_59846();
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
