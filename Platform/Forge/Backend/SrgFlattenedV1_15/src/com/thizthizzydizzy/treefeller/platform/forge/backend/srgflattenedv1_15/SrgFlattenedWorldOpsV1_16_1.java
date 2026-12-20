package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened.SrgFlattenedWorldOpsV1_16;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedWorldOpsV1_16_1 extends SrgFlattenedWorldOpsV1_16{
    @Override protected Registry<Biome> biomeRegistry(ServerWorld level){
        return Registry.field_212624_m;
    }
}
