package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.world.server.ServerWorld;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.api.registry.RegistryType;
import org.spongepowered.api.registry.RegistryRoots;
public interface SpongeBiomes{
    RegistryType<Biome> TYPE=RegistryType.of(RegistryRoots.MINECRAFT,ResourceKey.minecraft("worldgen/biome"));
    Biome biome(ServerWorld world,int x,int y,int z);
    default String name(ServerWorld world,int x,int y,int z){return world.registry(TYPE).valueKey(biome(world,x,y,z)).formatted();}
    default void setBiome(ServerWorld world,int x,int y,int z,Biome biome){world.setBiome(x,y,z,biome);}
}
