package com.thizthizzydizzy.treefeller.platform.sponge.version.v17;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeHeights;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.api.world.server.ServerWorld;
public final class SpongeHeightsV17 implements SpongeHeights{
    @Override public int min(ServerWorld world){return ((LevelHeightAccessor)world).getMinY();}
    @Override public int max(ServerWorld world){return min(world)+((LevelHeightAccessor)world).getHeight();}
}
