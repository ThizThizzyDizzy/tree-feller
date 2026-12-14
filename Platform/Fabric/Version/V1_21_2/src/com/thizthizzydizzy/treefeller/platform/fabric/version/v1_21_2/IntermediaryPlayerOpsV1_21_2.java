package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_5.IntermediaryPlayerOpsV1_20_5;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_3218;
public class IntermediaryPlayerOpsV1_21_2 extends IntermediaryPlayerOpsV1_20_5{
    @Override public void damageEntity(class_3218 world, class_1309 target, float damage){
        target.method_64397(world, world.method_48963().method_48809(), damage);
    }
    @Override protected void observeExplosionPacket(Object value, PacketSink sink){
        class_2664 packet = (class_2664)value;
        class_243 center = packet.comp_2883();
        sink.explosion(new ExplosionObservation(center.field_1352, center.field_1351, center.field_1350, -1));
    }
}
