package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2.MojangWorldOpsV1_21_5;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
public class MojangWorldOpsV1_21_11 extends MojangWorldOpsV1_21_5{
    @Override public String getBiome(ServerLevel level, BlockPos pos){
        return level.getBiome(pos).unwrapKey().map(k -> k.identifier().toString()).orElse("minecraft:plains");
    }
    @Override public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Holder<Biome> holder = level.registryAccess().lookupOrThrow(Registries.BIOME)
                .getOrThrow(ResourceKey.create(Registries.BIOME, Identifier.parse(biomeId)));
        setBiomeHolder(level, x, y, z, holder);
    }
    @Override public int getRandomTickSpeed(ServerLevel level){
        return level.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, ServerLevel level, int value){
        level.getGameRules().set(GameRules.RANDOM_TICK_SPEED, value, server);
    }
    @Override public boolean getMobSpawning(ServerLevel level){
        return level.getGameRules().get(GameRules.SPAWN_MOBS);
    }
    @Override public void setMobSpawning(MinecraftServer server, ServerLevel level, boolean value){
        level.getGameRules().set(GameRules.SPAWN_MOBS, value, server);
    }
    @Override public boolean getDaylightCycle(ServerLevel level){
        return level.getGameRules().get(GameRules.ADVANCE_TIME);
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerLevel level, boolean value){
        level.getGameRules().set(GameRules.ADVANCE_TIME, value, server);
    }
    @Override public boolean isClientSide(ServerLevel level){return level.isClientSide();}
}
