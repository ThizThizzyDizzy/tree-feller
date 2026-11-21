package com.thizthizzydizzy.treefeller.platform.sponge.version.v9;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeHeights;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.api.world.server.ServerWorld;
public final class SpongeHeightsV9 implements SpongeHeights{
    @Override public int min(ServerWorld world){return ((LevelHeightAccessor)world).getMinBuildHeight();}
    @Override public int max(ServerWorld world){return min(world)+((LevelHeightAccessor)world).getHeight();}
}
