package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import java.util.Map;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
public class MojangRegistriesV1_20_2 implements MojangRegistries{
    protected ResourceLocation parseId(String value){
        return new ResourceLocation(value);
    }
    @Override public void collectBlocks(Map<String, Block> out){
        for(Block block : BuiltInRegistries.BLOCK){
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if(id!=null)out.put(id.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, Item> out){
        for(Item item : BuiltInRegistries.ITEM){
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if(id!=null)out.put(id.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, ParticleType<?>> out){
        for(ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE){
            ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if(id!=null)out.put(id.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, SoundEvent> out){
        for(SoundEvent sound : BuiltInRegistries.SOUND_EVENT){
            ResourceLocation id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
            if(id!=null)out.put(id.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(Enchantment enchantment : BuiltInRegistries.ENCHANTMENT){
            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
            if(id!=null)out.put(id.toString(), enchantment);
        }
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.registryAccess().registry(Registries.BIOME).ifPresent(registry ->
                registry.holders().forEach(holder -> out.put(holder.key().location().toString(), holder.value())));
    }
    @Override public String blockId(Block block){
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String itemId(Item item){
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String particleId(ParticleType<?> type){
        ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
        return id==null ? "" : id.toString();
    }
    @Override public String soundId(SoundEvent sound){
        ResourceLocation id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        return id==null ? "" : id.toString();
    }
    @Override public EntityType<?> entityType(String id){
        return BuiltInRegistries.ENTITY_TYPE.get(parseId(id));
    }
    @Override public String dimensionId(ServerLevel level){
        return level.dimension().location().toString();
    }
    @Override public SoundEvent soundOrCreate(String id){
        ResourceLocation key = parseId(id);
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(key);
        return sound!=null ? sound : SoundEvent.createVariableRangeEvent(key);
    }
}
