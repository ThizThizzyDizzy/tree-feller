package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2.IntermediaryWorldOpsV1_18_2;
import net.minecraft.class_1959;
import net.minecraft.class_2378;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
public class IntermediaryWorldOpsV1_19 extends IntermediaryWorldOpsV1_18_2{
    protected void markChunkDirty(class_2818 chunk){chunk.method_12008(true);}
    @SuppressWarnings("unchecked")
    protected void writeSectionBiome(class_3218 world, int x, int y, int z, class_6880<class_1959> holder){
        int[] quart = sampleQuart(world, x, y, z);
        class_2818 chunk = world.method_8497(quart[0]>>2, quart[2]>>2);
        int idx = world.method_31602(quart[1]<<2);
        class_2826[] sections = chunk.method_12006();
        if(idx>=0 && idx<sections.length){
            class_2841<class_6880<class_1959>> container = (class_2841<class_6880<class_1959>>)sections[idx].method_38294();
            container.method_12328(quart[0] & 3, quart[1] & 3, quart[2] & 3, holder);
            markChunkDirty(chunk);
        }
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = world.method_30349().method_30530(class_2378.field_25114);
        class_5321<class_1959> key = class_5321.method_29179(class_2378.field_25114, IntermediaryVersions.registries.id(biomeId));
        class_6880<class_1959> holder = registry.method_40264(key).orElseThrow(() -> new IllegalArgumentException("Unknown biome: "+biomeId));
        writeSectionBiome(world, x, y, z, holder);
    }
    @Override public void playSound(class_3218 world, double x, double y, double z, class_3414 sound, float volume, float pitch){
        world.method_43128(null, x, y, z, sound, class_3419.field_15245, volume, pitch);
    }
}
