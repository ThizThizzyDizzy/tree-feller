package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_6;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2.IntermediaryNbtOpsV1_21_5;
import net.minecraft.class_11352;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_8942;
public class IntermediaryNbtOpsV1_21_6 extends IntermediaryNbtOpsV1_21_5{
    @Override public void readBlockEntity(class_3218 world, class_2680 state, class_2586 entity, byte[] bytes){
        if(entity==null)return;
        entity.method_58690(class_11352.method_71417(class_8942.field_60348, world.method_30349(), fromBytes(bytes)));
        entity.method_5431();
    }
}
