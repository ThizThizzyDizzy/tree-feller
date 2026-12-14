package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_11;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_6.IntermediaryPlayerOpsV1_21_6;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
public class IntermediaryPlayerOpsV1_21_11 extends IntermediaryPlayerOpsV1_21_6{
    @Override public FallVector entityPos(class_1297 entity){
        class_243 p = entity.method_73189();
        return new FallVector(p.field_1352, p.field_1351, p.field_1350);
    }
    @Override public boolean isOperator(MinecraftServer server, class_3222 player){
        return server.method_3760().method_14569(player.method_72498());
    }
    @Override protected void observeExplosionPacket(Object value, PacketSink sink){
        class_2664 packet = (class_2664)value;
        class_243 center = packet.comp_2883();
        sink.explosion(new ExplosionObservation(center.field_1352, center.field_1351, center.field_1350, packet.comp_4595()));
    }
}
