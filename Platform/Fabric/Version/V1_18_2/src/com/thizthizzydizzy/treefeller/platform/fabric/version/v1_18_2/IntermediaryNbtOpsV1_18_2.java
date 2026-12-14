package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17.IntermediaryNbtOpsV1_17;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_3218;
public class IntermediaryNbtOpsV1_18_2 extends IntermediaryNbtOpsV1_17{
    @Override public byte[] writeBlockEntity(class_3218 world, class_2586 entity){
        if(entity==null)return toBytes(new class_2487());
        return toBytes(entity.method_38242());
    }
}
