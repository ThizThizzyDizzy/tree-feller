package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryRegistriesV1_14;
import net.minecraft.class_3218;
public class IntermediaryRegistriesV1_16 extends IntermediaryRegistriesV1_14{
    @Override public String dimensionId(class_3218 world){
        return world.method_27983().method_29177().toString();
    }
}
