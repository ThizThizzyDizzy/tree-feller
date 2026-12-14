package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_3218;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
public class IntermediaryWorldOpsV1_18_2 extends IntermediaryWorldOpsV1_18{
    @Override public String getBiome(class_3218 world, class_2338 pos){
        class_6880<class_1959> entry = world.method_23753(pos);
        return entry.method_40230().map(k -> k.method_29177().toString()).orElse("minecraft:plains");
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = world.method_30349().method_30530(class_2378.field_25114);
        class_5321<class_1959> key = class_5321.method_29179(class_2378.field_25114, IntermediaryVersions.registries.id(biomeId));
        class_6880<class_1959> holder = registry.method_40264(key).orElseThrow(() -> new IllegalArgumentException("Unknown biome: "+biomeId));
        int[] quart = sampleQuart(world, x, y, z);
        class_2818 chunk = world.method_8497(quart[0]>>2, quart[2]>>2);
        int idx = world.method_31602(quart[1]<<2);
        class_2826[] sections = chunk.method_12006();
        if(idx>=0 && idx<sections.length){
            class_2841<class_6880<class_1959>> container = sections[idx].method_38294();
            container.method_12328(quart[0] & 3, quart[1] & 3, quart[2] & 3, holder);
            chunk.method_12008(true);
        }
    }
}
