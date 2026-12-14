package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.FabricTestOutputRecorderV1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3.IntermediaryWorldOpsV1_19_3;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2390;
import net.minecraft.class_2394;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_6880;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;
public class IntermediaryWorldOpsV1_21_2 extends IntermediaryWorldOpsV1_19_3{
    @Override protected void markChunkDirty(class_2818 chunk){chunk.method_65063();}
    @Override public int maxHeight(class_3218 world){return world.method_31600();}
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = world.method_30349().method_30530(class_7924.field_41236);
        class_6880<class_1959> holder = registry.method_10223(IntermediaryVersions.registries.id(biomeId))
                .orElseThrow(() -> new IllegalArgumentException("Unknown biome: "+biomeId));
        writeSectionBiome(world, x, y, z, holder);
    }
    @Override public int getRandomTickSpeed(class_3218 world){return world.method_64395().method_8356(class_1928.field_19399);}
    @Override public void setRandomTickSpeed(MinecraftServer server, class_3218 world, int value){
        world.method_64395().method_20746(class_1928.field_19399).method_35236(value, server);
    }
    @Override public boolean getMobSpawning(class_3218 world){return world.method_64395().method_8355(class_1928.field_19390);}
    @Override public void setMobSpawning(MinecraftServer server, class_3218 world, boolean value){
        world.method_64395().method_20746(class_1928.field_19390).method_20758(value, server);
    }
    @Override public boolean getDaylightCycle(class_3218 world){return world.method_64395().method_8355(class_1928.field_19396);}
    @Override public void setDaylightCycle(MinecraftServer server, class_3218 world, boolean value){
        world.method_64395().method_20746(class_1928.field_19396).method_20758(value, server);
    }
    @Override public class_2394 dustParticle(int r, int g, int b, float scale){
        int rgb = ((r & 0xFF)<<16) | ((g & 0xFF)<<8) | (b & 0xFF);
        return new class_2390(rgb, scale);
    }
    @Override public void sendParticles(class_3218 world, class_2394 effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        if(IntermediaryVersions.structuredModelData){
            world.method_14199(effect, false, false, x, y, z, count, dx, dy, dz, speed);
        }else{
            super.sendParticles(world, effect, x, y, z, count, dx, dy, dz, speed);
        }
    }
    @Override public void createExplosion(class_3218 world, double x, double y, double z, float power, boolean fire){
        if(!FabricTestOutputRecorderV1_14.hasActiveRecorder()){
            world.method_8537(null, x, y, z, power, fire, class_1937.class_7867.field_40891);
            return;
        }
        int cx = (int)Math.floor(x), cy = (int)Math.floor(y), cz = (int)Math.floor(z);
        int radius = power<=0f ? 0 : Math.min(8, Math.max(1, (int)Math.ceil(power*2f)));
        int before = radius==0 ? 0 : countNonAir(world, cx, cy, cz, radius);
        world.method_8537(null, x, y, z, power, fire, class_1937.class_7867.field_40891);
        int after = radius==0 ? 0 : countNonAir(world, cx, cy, cz, radius);
        FabricTestOutputRecorderV1_14.onExplosion(world, x, y, z, Math.max(0, before-after));
    }
    private static int countNonAir(class_3218 world, int cx, int cy, int cz, int radius){
        int count = 0;
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for(int dx = -radius; dx<=radius; dx++){
            for(int dy = -radius; dy<=radius; dy++){
                for(int dz = -radius; dz<=radius; dz++){
                    cursor.method_10103(cx+dx, cy+dy, cz+dz);
                    if(!world.method_8320(cursor).method_26215())count++;
                }
            }
        }
        return count;
    }
}
