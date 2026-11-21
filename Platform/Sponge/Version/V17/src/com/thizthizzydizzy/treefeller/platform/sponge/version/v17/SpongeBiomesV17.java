package com.thizthizzydizzy.treefeller.platform.sponge.version.v17;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeBiomes;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.world.server.ServerWorld;
import net.minecraft.world.level.LevelReader;
public final class SpongeBiomesV17 implements SpongeBiomes{
    @Override public Biome biome(ServerWorld world,int x,int y,int z){return (Biome)(Object)((LevelReader)world).getNoiseBiome(x>>2,y>>2,z>>2).value();}
    @Override public void setBiome(ServerWorld world,int x,int y,int z,Biome biome){
        ServerLevel level=(ServerLevel)world;LevelChunk chunk=level.getChunk(x>>4,z>>4);
        ((PalettedContainer)chunk.getSection(level.getSectionIndex(y)).getBiomes()).getAndSet((x>>2)&3,(y>>2)&3,(z>>2)&3,((Registry)world.registry(TYPE)).wrapAsHolder(biome));
    }
}
