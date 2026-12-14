package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16.IntermediaryWorldOpsV1_16;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1160;
import net.minecraft.class_1297;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2390;
import net.minecraft.class_2394;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
public class IntermediaryWorldOpsV1_17 extends IntermediaryWorldOpsV1_16{
    @Override public int minHeight(class_3218 world){return world.method_31607();}
    @Override public int maxHeight(class_3218 world){return world.method_31600();}
    protected class_2378<class_1959> biomeRegistry(class_3218 world){
        return world.method_30349().method_30530(class_2378.field_25114);
    }
    @Override public String getBiome(class_3218 world, class_2338 pos){
        class_2378<class_1959> registry = biomeRegistry(world);
        class_2960 key = registry.method_10221(world.method_23753(pos));
        return key==null ? "minecraft:plains" : key.toString();
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = biomeRegistry(world);
        class_1959 biome = registry.method_10223(IntermediaryVersions.registries.id(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        writeBiomeArray(world, x, y, z, biome);
    }
    @Override public class_2394 dustParticle(int r, int g, int b, float scale){
        return new class_2390(new class_1160(r/255.0f, g/255.0f, b/255.0f), scale);
    }
    @Override public List<class_1297> allEntities(class_3218 world){
        List<class_1297> result = new ArrayList<>();
        for(class_1297 e : world.method_27909())result.add(e);
        return result;
    }
}
