package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17.IntermediaryRegistriesV1_17;
import java.util.Map;
import net.minecraft.class_1959;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.server.MinecraftServer;
public class IntermediaryRegistriesV1_18_2 extends IntermediaryRegistriesV1_17{
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        class_2378<class_1959> registry = server.method_30611().method_30530(class_2378.field_25114);
        for(class_1959 biome : registry){
            class_2960 key = registry.method_10221(biome);
            if(key!=null)out.put(key.toString(), biome);
        }
    }
}
