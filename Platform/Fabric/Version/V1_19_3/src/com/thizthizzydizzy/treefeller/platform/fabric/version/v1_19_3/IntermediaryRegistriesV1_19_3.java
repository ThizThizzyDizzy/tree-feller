package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16.IntermediaryRegistriesV1_16;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_1887;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2378;
import net.minecraft.class_2396;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;
public class IntermediaryRegistriesV1_19_3 extends IntermediaryRegistriesV1_16{
    @Override public void collectBlocks(Map<String, class_2248> out){
        for(class_2248 block : class_7923.field_41175){
            class_2960 key = class_7923.field_41175.method_10221(block);
            if(key!=null)out.put(key.toString(), block);
        }
    }
    @Override public void collectItems(Map<String, class_1792> out){
        for(class_1792 item : class_7923.field_41178){
            class_2960 key = class_7923.field_41178.method_10221(item);
            if(key!=null)out.put(key.toString(), item);
        }
    }
    @Override public void collectParticles(Map<String, class_2396<?>> out){
        for(class_2396<?> type : class_7923.field_41180){
            class_2960 key = class_7923.field_41180.method_10221(type);
            if(key!=null)out.put(key.toString(), type);
        }
    }
    @Override public void collectSounds(Map<String, class_3414> out){
        for(class_3414 sound : class_7923.field_41172){
            class_2960 key = class_7923.field_41172.method_10221(sound);
            if(key!=null)out.put(key.toString(), sound);
        }
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(class_1887 enchantment : class_7923.field_41176){
            class_2960 key = class_7923.field_41176.method_10221(enchantment);
            if(key!=null)out.put(key.toString(), enchantment);
        }
    }
    @Override public void collectBiomes(MinecraftServer server, Map<String, Object> out){
        class_2378<class_1959> registry = server.method_30611().method_30530(class_7924.field_41236);
        for(class_1959 biome : registry){
            class_2960 key = registry.method_10221(biome);
            if(key!=null)out.put(key.toString(), biome);
        }
    }
    @Override public String blockId(class_2248 block){
        class_2960 key = class_7923.field_41175.method_10221(block);
        return key==null ? "minecraft:air" : key.toString();
    }
    @Override public String itemId(class_1792 item){
        class_2960 key = class_7923.field_41178.method_10221(item);
        return key==null ? "minecraft:air" : key.toString();
    }
    @Override public String particleId(class_2396<?> type){
        class_2960 key = class_7923.field_41180.method_10221(type);
        return key==null ? "" : key.toString();
    }
    @Override public String soundId(class_3414 sound){
        return sound==null ? "" : sound.method_14833().toString();
    }
    @Override public class_1299<?> entityType(String id){
        return class_7923.field_41177.method_10223(id(id));
    }
    @Override public class_3414 soundOrCreate(String id){
        class_2960 key = id(id);
        class_3414 sound = class_7923.field_41172.method_10223(key);
        return sound!=null ? sound : class_3414.method_47908(key);
    }
}
