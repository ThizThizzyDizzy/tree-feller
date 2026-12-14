package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryWorldOpsV1_14;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
public class IntermediaryWorldOpsV1_15 extends IntermediaryWorldOpsV1_14{
    @Override public String getBiome(class_3218 world, class_2338 pos){
        class_2960 key = legacyBiomeRegistry().method_10221(world.method_23753(pos));
        return key==null ? "minecraft:plains" : key.toString();
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_1959 biome = legacyBiomeRegistry().method_10223(IntermediaryVersions.registries.id(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        IntermediaryWorldOpsV1_16.writeBiomeArray(world, x, y, z, biome);
    }
}
