package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19.IntermediaryWorldOpsV1_19;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2378;
import net.minecraft.class_2390;
import net.minecraft.class_2394;
import net.minecraft.class_3218;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_7924;
import org.joml.Vector3f;
public class IntermediaryWorldOpsV1_19_3 extends IntermediaryWorldOpsV1_19{
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = world.method_30349().method_30530(class_7924.field_41236);
        class_5321<class_1959> key = class_5321.method_29179(class_7924.field_41236, IntermediaryVersions.registries.id(biomeId));
        class_6880<class_1959> holder = registry.method_40264(key).orElseThrow(() -> new IllegalArgumentException("Unknown biome: "+biomeId));
        writeSectionBiome(world, x, y, z, holder);
    }
    @Override public class_2394 dustParticle(int r, int g, int b, float scale){
        return new class_2390(new Vector3f(r/255.0f, g/255.0f, b/255.0f), scale);
    }
    @Override public void createExplosion(class_3218 world, double x, double y, double z, float power, boolean fire){
        world.method_8537(null, x, y, z, power, fire, class_1937.class_7867.field_40891);
    }
}
