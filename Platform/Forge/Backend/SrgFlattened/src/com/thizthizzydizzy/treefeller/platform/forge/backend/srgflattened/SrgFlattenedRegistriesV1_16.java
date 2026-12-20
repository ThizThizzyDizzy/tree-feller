package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.particles.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedRegistriesV1_16 implements SrgFlattenedRegistries{
    protected ResourceLocation parseId(String value){return new ResourceLocation(value);}
    @Override public void collectBlocks(Map<String, Block> out){
        for(Block block : Registry.field_212618_g){
            ResourceLocation id = Registry.field_212618_g.func_177774_c(block);
            if(id!=null)out.put(id.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, Item> out){
        for(Item item : Registry.field_212630_s){
            ResourceLocation id = Registry.field_212630_s.func_177774_c(item);
            if(id!=null)out.put(id.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, ParticleType<?>> out){
        for(ParticleType<?> type : Registry.field_212632_u){
            ResourceLocation id = Registry.field_212632_u.func_177774_c(type);
            if(id!=null)out.put(id.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, SoundEvent> out){
        for(SoundEvent sound : Registry.field_212633_v){
            ResourceLocation id = Registry.field_212633_v.func_177774_c(sound);
            if(id!=null)out.put(id.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(Enchantment enchantment : Registry.field_212628_q){
            ResourceLocation id = Registry.field_212628_q.func_177774_c(enchantment);
            if(id!=null)out.put(id.toString(), enchantment);
        }
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        server.func_244267_aX().func_230521_a_(Registry.field_239720_u_).ifPresent(registry -> {
            for(Biome biome : registry){
                ResourceLocation id = registry.func_177774_c(biome);
                if(id!=null)out.put(id.toString(), biome);
            }
        });
    }
    @Override public String blockId(Block block){
        ResourceLocation id = Registry.field_212618_g.func_177774_c(block);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String itemId(Item item){
        ResourceLocation id = Registry.field_212630_s.func_177774_c(item);
        return id==null ? "minecraft:air" : id.toString();
    }
    @Override public String particleId(ParticleType<?> type){
        ResourceLocation id = Registry.field_212632_u.func_177774_c(type);
        return id==null ? "" : id.toString();
    }
    @Override public String soundId(SoundEvent sound){
        ResourceLocation id = Registry.field_212633_v.func_177774_c(sound);
        return id==null ? "" : id.toString();
    }
    @Override public EntityType<?> entityType(String id){
        return Registry.field_212629_r.func_82594_a(parseId(id));
    }
    @Override public String dimensionId(ServerWorld level){
        return level.func_234923_W_().func_240901_a_().toString();
    }
    @Override public SoundEvent soundOrCreate(String id){
        ResourceLocation key = parseId(id);
        SoundEvent sound = Registry.field_212633_v.func_82594_a(key);
        return sound!=null ? sound : new SoundEvent(key);
    }
}
