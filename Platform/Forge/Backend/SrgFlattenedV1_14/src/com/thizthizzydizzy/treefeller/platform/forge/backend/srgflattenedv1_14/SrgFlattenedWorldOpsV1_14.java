package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_14;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15.SrgFlattenedWorldOpsV1_15;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedWorldOpsV1_14 extends SrgFlattenedWorldOpsV1_15{
    @Override public String getBiome(ServerWorld level, BlockPos pos){
        ResourceLocation id = Registry.field_212624_m.func_177774_c(level.func_180494_b(pos));
        return id==null ? "minecraft:plains" : id.toString();
    }
    @Override public void setBiome(ServerWorld level, int x, int y, int z, String biomeId){
        Biome biome = Registry.field_212624_m.func_82594_a(new ResourceLocation(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        Chunk chunk = level.func_212866_a_(x>>4, z>>4);
        Biome[] biomes = chunk.func_201590_e();
        biomes[((z & 15)<<4) | (x & 15)] = biome;
        chunk.func_76630_e();
    }
}
