package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangRegistriesV1_20_2;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.enchantment.Enchantment;
public class MojangRegistriesV1_21 extends MojangRegistriesV1_20_2{
    @Override protected ResourceLocation parseId(String value){
        return ResourceLocation.parse(MojangMaterials.name(value));
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        Registry<Enchantment> registry = server.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for(Enchantment ench : registry){
            ResourceLocation key = registry.getKey(ench);
            if(key!=null)out.put(key.toString(), ench);
        }
    }
}
