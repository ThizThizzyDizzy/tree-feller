package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21.MojangRegistriesV1_21;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
public class MojangRegistriesV1_21_2 extends MojangRegistriesV1_21{
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        server.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(registry ->
                registry.listElements().forEach(holder -> out.put(holder.key().location().toString(), holder.value())));
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.registryAccess().lookup(Registries.BIOME).ifPresent(registry ->
                registry.listElements().forEach(holder -> out.put(holder.key().location().toString(), holder.value())));
    }
    @Override public EntityType<?> entityType(String id){
        return BuiltInRegistries.ENTITY_TYPE.getValue(parseId(id));
    }
    @Override public SoundEvent soundOrCreate(String id){
        ResourceLocation key = parseId(id);
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(key);
        return sound!=null ? sound : SoundEvent.createVariableRangeEvent(key);
    }
}
