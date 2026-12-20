package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened.SrgFlattenedRegistriesV1_16;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
public class SrgFlattenedRegistriesV1_16_1 extends SrgFlattenedRegistriesV1_16{
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        for(Biome biome : Registry.field_212624_m){
            ResourceLocation id = Registry.field_212624_m.func_177774_c(biome);
            if(id!=null)out.put(id.toString(), biome);
        }
    }
}
