package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_11;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2.IntermediaryWorldOpsV1_21_5;
import net.minecraft.class_1928;
import net.minecraft.class_3218;
import net.minecraft.server.MinecraftServer;
public class IntermediaryWorldOpsV1_21_11 extends IntermediaryWorldOpsV1_21_5{
    @Override public int getRandomTickSpeed(class_3218 world){
        return world.method_64395().method_76185(class_1928.field_19399);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, class_3218 world, int value){
        world.method_64395().method_76186(class_1928.field_19399, value, server);
    }
    @Override public boolean getMobSpawning(class_3218 world){
        return world.method_64395().method_76185(class_1928.field_19390);
    }
    @Override public void setMobSpawning(MinecraftServer server, class_3218 world, boolean value){
        world.method_64395().method_76186(class_1928.field_19390, value, server);
    }
    @Override public boolean getDaylightCycle(class_3218 world){
        return world.method_64395().method_76185(class_1928.field_19396);
    }
    @Override public void setDaylightCycle(MinecraftServer server, class_3218 world, boolean value){
        world.method_64395().method_76186(class_1928.field_19396, value, server);
    }
}
