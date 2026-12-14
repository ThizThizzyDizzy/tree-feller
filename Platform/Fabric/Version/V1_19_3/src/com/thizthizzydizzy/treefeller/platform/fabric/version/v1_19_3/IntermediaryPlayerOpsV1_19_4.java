package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3;
import net.minecraft.class_1309;
import net.minecraft.class_3218;
import net.minecraft.class_8042;
public class IntermediaryPlayerOpsV1_19_4 extends IntermediaryPlayerOpsV1_19_3{
    @Override public void damageEntity(class_3218 world, class_1309 target, float damage){
        target.method_5643(world.method_48963().method_48809(), damage);
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof class_8042){
            for(Object sub : ((class_8042)value).method_48324())observePacket(sub, sink);
            return;
        }
        super.observePacket(value, sink);
    }
}
