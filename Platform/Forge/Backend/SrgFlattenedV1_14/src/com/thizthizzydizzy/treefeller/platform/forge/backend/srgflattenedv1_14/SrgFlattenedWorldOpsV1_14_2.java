package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_14;
import java.lang.reflect.Method;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedWorldOpsV1_14_2 extends SrgFlattenedWorldOpsV1_14{
    // 1.14.2 still uses string keys. The typed API replaced these methods in 1.14.3.
    private static final Method GET_INT, GET_BOOLEAN, SET;
    static{
        try{
            GET_INT = GameRules.class.getMethod("func_180263_c", String.class);
            GET_BOOLEAN = GameRules.class.getMethod("func_82766_b", String.class);
            SET = GameRules.class.getMethod("func_82764_b", String.class, String.class, MinecraftServer.class);
        }catch(NoSuchMethodException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    private static Object rule(ServerWorld level, Method method, Object... args){
        try{
            return method.invoke(level.func_82736_K(), args);
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot access game rule "+args[0], ex);
        }
    }
    @Override public int getRandomTickSpeed(ServerWorld level){
        return (int)rule(level, GET_INT, "randomTickSpeed");
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, ServerWorld level, int value){
        rule(level, SET, "randomTickSpeed", Integer.toString(value), server);
    }
    @Override public boolean getMobSpawning(ServerWorld level){
        return (boolean)rule(level, GET_BOOLEAN, "doMobSpawning");
    }
    @Override public void setMobSpawning(MinecraftServer server, ServerWorld level, boolean value){
        rule(level, SET, "doMobSpawning", Boolean.toString(value), server);
    }
    @Override public boolean getDaylightCycle(ServerWorld level){
        return (boolean)rule(level, GET_BOOLEAN, "doDaylightCycle");
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerWorld level, boolean value){
        rule(level, SET, "doDaylightCycle", Boolean.toString(value), server);
    }
}
