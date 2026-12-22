package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_1927;
import net.minecraft.class_1928;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.server.MinecraftServer;
public class IntermediaryWorldOpsV1_14 implements IntermediaryWorldOps{
    private static final Field ENTITIES_BY_ID;
    static{
        Field found = null;
        for(Field f : class_3218.class.getDeclaredFields()){
            if(Int2ObjectMap.class.isAssignableFrom(f.getType())){
                f.setAccessible(true);
                found = f;
                break;
            }
        }
        ENTITIES_BY_ID = found;
    }
    @Override public int minHeight(class_3218 world){return 0;}
    @Override public int maxHeight(class_3218 world){return 256;}
    protected static class_2378<class_1959> legacyBiomeRegistry(){return class_2378.field_11153;}
    @Override public String getBiome(class_3218 world, class_2338 pos){
        class_1959 biome = world.method_8310(pos);
        class_2960 key = class_2378.field_11153.method_10221(biome);
        return key==null ? "minecraft:plains" : key.toString();
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_1959 biome = class_2378.field_11153.method_10223(IntermediaryVersions.registries.id(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        class_2818 chunk = world.method_8497(x>>4, z>>4);
        class_1959[] biomes = chunk.method_12036();
        if(biomes!=null){
            int index = ((z & 15)<<4) | (x & 15);
            if(index>=0 && index<biomes.length)biomes[index] = biome;
            chunk.method_12008(true);
        }
    }
    @Override public class_2394 dustParticle(int r, int g, int b, float scale){
        return new class_2390(r/255.0f, g/255.0f, b/255.0f, scale);
    }
    @SuppressWarnings("unchecked")
    @Override public class_2394 itemParticle(class_2396<?> type, class_1799 stack){
        return new class_2392((class_2396<class_2392>)type, stack);
    }
    @SuppressWarnings("unchecked")
    @Override public class_2394 blockParticle(class_2396<?> type, class_2680 state){
        return new class_2388((class_2396<class_2388>)type, state);
    }
    @Override public void sendParticles(class_3218 world, class_2394 effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        world.method_14199(effect, x, y, z, count, dx, dy, dz, speed);
    }
    @Override public void playSound(class_3218 world, double x, double y, double z, class_3414 sound, float volume, float pitch){
        world.method_8465(null, x, y, z, sound, class_3419.field_15245, volume, pitch);
    }
    @Override public void createExplosion(class_3218 world, double x, double y, double z, float power, boolean fire){
        world.method_8537(null, x, y, z, power, fire, class_1927.class_4179.field_18687);
    }
    @SuppressWarnings("unchecked")
    @Override public List<class_1297> allEntities(class_3218 world){
        List<class_1297> result = new ArrayList<>();
        if(ENTITIES_BY_ID!=null){
            try{
                Int2ObjectMap<class_1297> map = (Int2ObjectMap<class_1297>)ENTITIES_BY_ID.get(world);
                if(map!=null)result.addAll(map.values());
            }catch(IllegalAccessException ex){
                throw new IllegalStateException(ex);
            }
        }
        return result;
    }
    @Override public int getRandomTickSpeed(class_3218 world){
        String raw = world.method_8450().method_8358().method_10558("randomTickSpeed");
        try{return raw.isEmpty() ? 3 : Integer.parseInt(raw);}
        catch(NumberFormatException ex){return 3;}
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, class_3218 world, int value){
        class_2487 nbt = world.method_8450().method_8358();
        nbt.method_10582("randomTickSpeed", String.valueOf(value));
        world.method_8450().method_8357(nbt);
    }
    @Override public boolean getMobSpawning(class_3218 world){
        String raw = world.method_8450().method_8358().method_10558("doMobSpawning");
        return raw.isEmpty() || Boolean.parseBoolean(raw);
    }
    @Override public void setMobSpawning(MinecraftServer server, class_3218 world, boolean value){
        class_2487 nbt = world.method_8450().method_8358();
        nbt.method_10582("doMobSpawning", String.valueOf(value));
        world.method_8450().method_8357(nbt);
    }
    @Override public boolean getDaylightCycle(class_3218 world){
        String raw = world.method_8450().method_8358().method_10558("doDaylightCycle");
        return raw.isEmpty() || Boolean.parseBoolean(raw);
    }
    @Override public void setDaylightCycle(MinecraftServer server, class_3218 world, boolean value){
        class_2487 nbt = world.method_8450().method_8358();
        nbt.method_10582("doDaylightCycle", String.valueOf(value));
        world.method_8450().method_8357(nbt);
    }
    @Override public void clearWeather(class_3218 world){
        world.method_8401().method_157(false);
        world.method_8401().method_147(false);
        world.method_8401().method_164(0);
        world.method_8401().method_173(0);
        world.method_8401().method_142(12000);
    }
    @Override public boolean canHarvest(class_2680 state, class_1799 tool){
        return state.method_11620().method_15805() || tool.method_7951(state);
    }
    @Override public boolean isAir(class_2680 state){
        String id = FabricMaterialsV1_14.name(state);
        return id.equals("minecraft:air") || id.equals("minecraft:cave_air") || id.equals("minecraft:void_air");
    }
    @Override public class_2248 blockOf(class_2680 state){return state.method_11614();}
    @Override public <T extends Comparable<T>> class_2680 setProperty(class_2680 state, class_2769<T> property, String value, boolean strict){
        return property.method_11900(value)
                .map(v -> state.method_11657(property, v))
                .orElseGet(() -> {
                    if(strict)throw new IllegalArgumentException("Invalid value "+value+" for property "+property.method_11899());
                    return state;
                });
    }
    @Override public boolean isPassable(class_3218 world, class_2338 pos, class_2680 state){
        if(FabricMaterialsV1_14.name(state).equals("minecraft:powder_snow"))return false;
        return state.method_11615(world, pos).method_1110();
    }
    @Override public void setTimeOfDay(class_3218 world, long ticks){
        world.method_8435(ticks);
    }
    @Override public long getTimeOfDay(class_3218 world){
        return world.method_8532();
    }
}
