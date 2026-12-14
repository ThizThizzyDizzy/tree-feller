package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
public class IntermediaryWorldOpsV1_21_5 extends IntermediaryWorldOpsV1_21_2{
    @Override public void playSound(class_3218 world, double x, double y, double z, class_3414 sound, float volume, float pitch){
        world.method_43128(null, x, y, z, sound, class_3419.field_15245, volume, pitch);
    }
}
