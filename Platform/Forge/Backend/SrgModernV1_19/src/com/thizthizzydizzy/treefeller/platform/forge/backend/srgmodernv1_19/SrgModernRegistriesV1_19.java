package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernRegistries;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
public class SrgModernRegistriesV1_19 implements SrgModernRegistries{
    protected ResourceLocation parseId(String value){return new ResourceLocation(value);}
    @Override public void collectBlocks(Map<String, Block> out){
        for(Block block : Registry.f_122824_){
            ResourceLocation id = Registry.f_122824_.m_7981_(block);
            if(id!=null)out.put(id.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, Item> out){
        for(Item item : Registry.f_122827_){
            ResourceLocation id = Registry.f_122827_.m_7981_(item);
            if(id!=null)out.put(id.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, ParticleType<?>> out){
        for(ParticleType<?> type : Registry.f_122829_){
            ResourceLocation id = Registry.f_122829_.m_7981_(type);
            if(id!=null)out.put(id.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, SoundEvent> out){
        for(SoundEvent sound : Registry.f_122821_){
            ResourceLocation id = Registry.f_122821_.m_7981_(sound);
            if(id!=null)out.put(id.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(Enchantment enchantment : Registry.f_122825_){
            ResourceLocation id = Registry.f_122825_.m_7981_(enchantment);
            if(id!=null)out.put(id.toString(), enchantment);
        }
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.m_206579_().m_6632_(Registry.f_122885_).ifPresent(registry ->
                registry.m_203611_().forEach(holder -> out.put(holder.m_205785_().m_135782_().toString(), holder.m_203334_())));
    }
    @Override public String blockId(Block block){
        ResourceLocation id = Registry.f_122824_.m_7981_(block);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String itemId(Item item){
        ResourceLocation id = Registry.f_122827_.m_7981_(item);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String particleId(ParticleType<?> type){
        ResourceLocation id = Registry.f_122829_.m_7981_(type);
        return id==null ? "" : id.toString();
    }
    @Override public String soundId(SoundEvent sound){
        ResourceLocation id = Registry.f_122821_.m_7981_(sound);
        return id==null ? "" : id.toString();
    }
    @Override public EntityType<?> entityType(String id){
        return Registry.f_122826_.m_7745_(parseId(id));
    }
    @Override public String dimensionId(ServerLevel level){
        return level.m_46472_().m_135782_().toString();
    }
    @Override public SoundEvent soundOrCreate(String id){
        ResourceLocation key = parseId(id);
        SoundEvent sound = Registry.f_122821_.m_7745_(key);
        return sound!=null ? sound : new SoundEvent(key);
    }
}
