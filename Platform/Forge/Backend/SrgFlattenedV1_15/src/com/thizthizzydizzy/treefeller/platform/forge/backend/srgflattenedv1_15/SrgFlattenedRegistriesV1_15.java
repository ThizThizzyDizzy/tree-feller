package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedRegistriesV1_15 extends SrgFlattenedRegistriesV1_16_1{
    @Override public String dimensionId(ServerWorld level){
        ResourceLocation id = DimensionType.func_212678_a(level.func_201675_m().func_186058_p());
        return id==null ? "minecraft:overworld" : id.toString();
    }
}
