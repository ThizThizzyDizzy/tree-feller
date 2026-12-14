package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryPlayerOpsV1_14;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2626;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
public class IntermediaryPlayerOpsV1_16 extends IntermediaryPlayerOpsV1_14{
    @Override public boolean isOnGround(class_1297 entity){return entity.method_24828();}
    @Override public void sendBlockChange(class_3222 player, class_2338 pos, class_2680 state){
        player.field_13987.method_14364(new class_2626(pos, state));
    }
}
