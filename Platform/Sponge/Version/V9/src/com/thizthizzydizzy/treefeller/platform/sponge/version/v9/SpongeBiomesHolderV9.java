package com.thizthizzydizzy.treefeller.platform.sponge.version.v9;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.world.server.ServerWorld;
public final class SpongeBiomesHolderV9 extends SpongeBiomesV9{
    @Override public Biome biome(ServerWorld world,int x,int y,int z){return (Biome)(Object)((LevelReader)world).getNoiseBiome(x>>2,y>>2,z>>2).value();}
    @Override public void setBiome(ServerWorld world,int x,int y,int z,Biome biome){
        ServerLevel level=(ServerLevel)world;LevelChunk chunk=level.getChunk(x>>4,z>>4);
        storage(world,x,y,z).getAndSet((x>>2)&3,(y>>2)&3,(z>>2)&3,((Registry)world.registry(TYPE)).getHolder(((Registry)world.registry(TYPE)).getId(biome)).get());
        chunk.setUnsaved(true);
    }
}
