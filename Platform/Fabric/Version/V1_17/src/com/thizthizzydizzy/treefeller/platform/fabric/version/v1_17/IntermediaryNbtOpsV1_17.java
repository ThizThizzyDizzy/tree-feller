package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16.IntermediaryNbtOpsV1_16_2;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
public class IntermediaryNbtOpsV1_17 extends IntermediaryNbtOpsV1_16_2{
    @Override public void readBlockEntity(class_3218 world, class_2680 state, class_2586 entity, byte[] bytes){
        if(entity==null)return;
        entity.method_11014(fromBytes(bytes));
        entity.method_5431();
    }
}
