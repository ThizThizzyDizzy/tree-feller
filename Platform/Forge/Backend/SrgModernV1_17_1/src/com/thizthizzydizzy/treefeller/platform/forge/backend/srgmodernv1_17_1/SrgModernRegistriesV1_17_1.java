package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_17_1;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19.SrgModernRegistriesV1_19;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
public class SrgModernRegistriesV1_17_1 extends SrgModernRegistriesV1_19{
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.m_129911_().m_6632_(Registry.f_122885_).ifPresent(registry -> {
            for(Biome biome : registry){
                ResourceLocation id = registry.m_7981_(biome);
                if(id!=null)out.put(id.toString(), biome);
            }
        });
    }
}
