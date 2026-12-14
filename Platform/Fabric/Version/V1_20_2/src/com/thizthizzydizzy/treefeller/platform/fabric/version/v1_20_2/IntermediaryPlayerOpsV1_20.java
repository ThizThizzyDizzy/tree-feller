package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3.IntermediaryPlayerOpsV1_19_4;
import net.minecraft.class_2168;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
public class IntermediaryPlayerOpsV1_20 extends IntermediaryPlayerOpsV1_19_4{
    @Override public class_3218 playerWorld(class_3222 player){return player.method_51469();}
    @Override public void sendSystemFeedback(class_2168 source, String message){
        source.method_9226(() -> literal(message), false);
    }
}
