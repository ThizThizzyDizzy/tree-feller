package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_1887;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2378;
import net.minecraft.class_2396;
import net.minecraft.class_2874;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.server.MinecraftServer;
public class IntermediaryRegistriesV1_14 implements IntermediaryRegistries{
    @Override public class_2960 id(String value){
        String normalized = FabricMaterialsV1_14.name(value);
        class_2960 parsed = class_2960.method_12829(normalized);
        if(parsed==null)throw new IllegalArgumentException("Invalid identifier: "+value);
        return parsed;
    }
    @Override public void collectBlocks(Map<String, class_2248> out){
        for(class_2248 block : class_2378.field_11146){
            class_2960 key = class_2378.field_11146.method_10221(block);
            if(key!=null)out.put(key.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, class_1792> out){
        for(class_1792 item : class_2378.field_11142){
            class_2960 key = class_2378.field_11142.method_10221(item);
            if(key!=null)out.put(key.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, class_2396<?>> out){
        for(class_2396<?> type : class_2378.field_11141){
            class_2960 key = class_2378.field_11141.method_10221(type);
            if(key!=null)out.put(key.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, class_3414> out){
        for(class_3414 sound : class_2378.field_11156){
            class_2960 key = class_2378.field_11156.method_10221(sound);
            if(key!=null)out.put(key.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(class_1887 enchantment : class_2378.field_11160){
            class_2960 key = class_2378.field_11160.method_10221(enchantment);
            if(key!=null)out.put(key.toString(), enchantment);
        }
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        for(class_1959 biome : class_2378.field_11153){
            class_2960 key = class_2378.field_11153.method_10221(biome);
            if(key!=null)out.put(key.toString(), biome);
        }
    }
    @Override public String blockId(class_2248 block){
        class_2960 key = class_2378.field_11146.method_10221(block);
        return key==null ? "minecraft:air" : key.toString();
    }
    @Override public String itemId(class_1792 item){
        class_2960 key = class_2378.field_11142.method_10221(item);
        return key==null ? "minecraft:air" : key.toString();
    }
    @Override public String particleId(class_2396<?> type){
        class_2960 key = class_2378.field_11141.method_10221(type);
        return key==null ? "" : key.toString();
    }
    @Override public String soundId(class_3414 sound){
        if(sound==null)return "";
        class_2960 key = class_2378.field_11156.method_10221(sound);
        if(key!=null)return key.toString();
        try{
            Field f = class_3414.class.getDeclaredField("field_14533");
            f.setAccessible(true);
            Object v = f.get(sound);
            return v==null ? "" : v.toString();
        }catch(ReflectiveOperationException ex){
            return "";
        }
    }
    @Override public class_1299<?> entityType(String id){
        return class_2378.field_11145.method_10223(id(id));
    }
    @Override public String dimensionId(class_3218 world){
        class_2874 type = world.method_8597().method_12460();
        class_2960 key = class_2378.field_11155.method_10221(type);
        return key==null ? "minecraft:overworld" : key.toString();
    }
    @Override public class_3414 soundOrCreate(String id){
        class_2960 key = id(id);
        class_3414 sound = class_2378.field_11156.method_10223(key);
        return sound!=null ? sound : new class_3414(key);
    }
}
