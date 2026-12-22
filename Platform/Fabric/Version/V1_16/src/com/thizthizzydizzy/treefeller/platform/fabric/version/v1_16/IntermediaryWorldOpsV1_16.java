package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.FabricMaterialsV1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryWorldOpsV1_14;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.class_1799;
import net.minecraft.class_1928;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_4543;
import net.minecraft.class_4545;
import net.minecraft.class_4548;
import net.minecraft.server.MinecraftServer;
public class IntermediaryWorldOpsV1_16 extends IntermediaryWorldOpsV1_14{
    @Override public boolean canHarvest(class_2680 state, class_1799 tool){
        return !state.method_29291() || tool.method_7951(state);
    }
    @Override public class_2248 blockOf(class_2680 state){return state.method_26204();}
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
        return state.method_26220(world, pos).method_1110();
    }
    @Override public String getBiome(class_3218 world, class_2338 pos){
        class_2960 key = legacyBiomeRegistry().method_10221(world.method_23753(pos));
        return key==null ? "minecraft:plains" : key.toString();
    }
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_1959 biome = legacyBiomeRegistry().method_10223(IntermediaryVersions.registries.id(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        writeBiomeArray(world, x, y, z, biome);
    }
    protected static void writeBiomeArray(class_3218 world, int x, int y, int z, class_1959 biome){
        BiomeArrayHelper.writeBiome(world, x, y, z, biome);
    }
    @Override public int getRandomTickSpeed(class_3218 world){
        return world.method_8450().method_8356(class_1928.field_19399);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, class_3218 world, int value){
        IntRuleHelper.set(world, value);
    }
    @Override public boolean getMobSpawning(class_3218 world){
        return world.method_8450().method_8355(class_1928.field_19390);
    }
    @Override public void setMobSpawning(MinecraftServer server, class_3218 world, boolean value){
        world.method_8450().method_20746(class_1928.field_19390).method_20758(value, server);
    }
    @Override public boolean getDaylightCycle(class_3218 world){
        return world.method_8450().method_8355(class_1928.field_19396);
    }
    @Override public void setDaylightCycle(MinecraftServer server, class_3218 world, boolean value){
        world.method_8450().method_20746(class_1928.field_19396).method_20758(value, server);
    }
    @Override public void setTimeOfDay(class_3218 world, long ticks){world.method_29199(ticks);}
    @Override public void clearWeather(class_3218 world){world.method_27910(12000, 0, false, false);}
    private static final class IntRuleHelper{
        private static final Method INT_RULE_DESERIALIZE;
        static{
            try{
                INT_RULE_DESERIALIZE = class_1928.class_4312.class.getDeclaredMethod("method_20777", String.class);
                INT_RULE_DESERIALIZE.setAccessible(true);
            }catch(ReflectiveOperationException ex){
                throw new ExceptionInInitializerError(ex);
            }
        }
        static void set(class_3218 world, int value){
            try{
                INT_RULE_DESERIALIZE.invoke(world.method_8450().method_20746(class_1928.field_19399), String.valueOf(value));
            }catch(ReflectiveOperationException ex){
                throw new IllegalStateException(ex);
            }
        }
    }
    private static final class BiomeArrayHelper{
        private static final Field BIOME_ARRAY_DATA;
        private static final Field BIOME_ACCESS_SEED;
        private static final Field BIOME_ACCESS_TYPE;
        static{
            Field found = null;
            for(Field f : class_4548.class.getDeclaredFields()){
                if(f.getType()==class_1959[].class){
                    f.setAccessible(true);
                    found = f;
                    break;
                }
            }
            BIOME_ARRAY_DATA = found;
            Field seed = null;
            Field type = null;
            try{
                seed = class_4543.class.getDeclaredField("field_20641");
                seed.setAccessible(true);
                type = class_4543.class.getDeclaredField("field_20642");
                type.setAccessible(true);
            }catch(NoSuchFieldException ignored){}
            BIOME_ACCESS_SEED = seed;
            BIOME_ACCESS_TYPE = type;
        }
        static void writeBiome(class_3218 world, int x, int y, int z, class_1959 biome){
            int[] quart = new int[]{x>>2, y>>2, z>>2};
            if(BIOME_ACCESS_SEED!=null && BIOME_ACCESS_TYPE!=null){
                try{
                    class_4543 access = world.method_22385();
                    long seed = BIOME_ACCESS_SEED.getLong(access);
                    class_4545 sampler = (class_4545)BIOME_ACCESS_TYPE.get(access);
                    if(sampler!=null){
                        sampler.method_22396(seed, x, y, z, (bx, by, bz) -> {
                            quart[0] = bx;
                            quart[1] = by;
                            quart[2] = bz;
                            return null;
                        });
                    }
                }catch(IllegalAccessException ex){
                    throw new IllegalStateException(ex);
                }
            }
            class_2818 chunk = world.method_8497(quart[0]>>2, quart[2]>>2);
            class_4548 array = chunk.method_12036();
            if(array!=null && BIOME_ARRAY_DATA!=null){
                try{
                    class_1959[] data = (class_1959[])BIOME_ARRAY_DATA.get(array);
                    int lx = quart[0] & 3;
                    int lz = quart[2] & 3;
                    int minY = IntermediaryVersions.world.minHeight(world);
                    int maxY = IntermediaryVersions.world.maxHeight(world);
                    int heightBiomes = Math.max(1, (maxY-minY)>>2);
                    int ly = Math.max(0, Math.min(heightBiomes-1, quart[1]-(minY>>2)));
                    int index = (ly<<4) | (lz<<2) | lx;
                    if(index>=0 && index<data.length)data[index] = biome;
                    chunk.method_12008(true);
                }catch(IllegalAccessException ex){
                    throw new IllegalStateException(ex);
                }
            }
        }
    }
}
