package com.thizthizzydizzy.treefeller.platform.sponge.version.v9;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeBiomes;
import java.lang.reflect.Method;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.world.server.ServerWorld;
public class SpongeBiomesV9 implements SpongeBiomes{
    // The palette accessor changed its return type in 1.19; resolve this one native signature once.
    private static final Method BIOMES;
    static{try{BIOMES=LevelChunkSection.class.getMethod("getBiomes");}catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}}
    protected static PalettedContainer storage(ServerWorld world,int x,int y,int z){
        ServerLevel level=(ServerLevel)world;
        try{return (PalettedContainer)BIOMES.invoke(level.getChunk(x>>4,z>>4).getSection(level.getSectionIndex(y)));}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot access native biome palette",ex);}
    }
    @Override public Biome biome(ServerWorld world,int x,int y,int z){return (Biome)storage(world,x,y,z).get((x>>2)&3,(y>>2)&3,(z>>2)&3);}
    @Override public void setBiome(ServerWorld world,int x,int y,int z,Biome biome){
        ServerLevel level=(ServerLevel)world;LevelChunk chunk=level.getChunk(x>>4,z>>4);
        storage(world,x,y,z).getAndSet((x>>2)&3,(y>>2)&3,(z>>2)&3,biome);
        chunk.setUnsaved(true);
    }
}
