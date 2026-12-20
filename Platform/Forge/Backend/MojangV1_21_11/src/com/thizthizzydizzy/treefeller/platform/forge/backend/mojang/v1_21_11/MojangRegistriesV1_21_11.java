package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangRegistries;
import java.util.Map;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
public class MojangRegistriesV1_21_11 implements MojangRegistries{
    @Override public void collectBlocks(Map<String, Block> out){
        for(Block block : BuiltInRegistries.BLOCK){
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if(id!=null)out.put(id.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, Item> out){
        for(Item item : BuiltInRegistries.ITEM){
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if(id!=null)out.put(id.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, ParticleType<?>> out){
        for(ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE){
            Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if(id!=null)out.put(id.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, SoundEvent> out){
        for(SoundEvent sound : BuiltInRegistries.SOUND_EVENT){
            Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
            if(id!=null)out.put(id.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        server.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(registry ->
                registry.listElements().forEach(holder -> out.put(holder.key().identifier().toString(), holder.value())));
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.registryAccess().lookup(Registries.BIOME).ifPresent(registry ->
                registry.listElements().forEach(holder -> out.put(holder.key().identifier().toString(), holder.value())));
    }
    @Override public String blockId(Block block){
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String itemId(Item item){
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String particleId(ParticleType<?> type){
        Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
        return id==null ? "" : id.toString();
    }
    @Override public String soundId(SoundEvent sound){
        Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        return id==null ? "" : id.toString();
    }
    @Override public EntityType<?> entityType(String id){
        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(MojangMaterials.name(id)));
    }
    @Override public String dimensionId(ServerLevel level){
        return level.dimension().identifier().toString();
    }
    @Override public SoundEvent soundOrCreate(String id){
        Identifier key = Identifier.parse(MojangMaterials.name(id));
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(key);
        return sound!=null ? sound : SoundEvent.createVariableRangeEvent(key);
    }
}
