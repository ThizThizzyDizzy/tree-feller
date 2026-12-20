package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import net.minecraft.class_2338;
import net.minecraft.class_2626;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
public class IntermediaryPlayerOpsV1_16 extends IntermediaryPlayerOpsV1_16_1{
    @Override public void sendBlockChange(class_3222 player, class_2338 pos, class_2680 state){
        player.field_13987.method_14364(new class_2626(pos, state));
    }
}
