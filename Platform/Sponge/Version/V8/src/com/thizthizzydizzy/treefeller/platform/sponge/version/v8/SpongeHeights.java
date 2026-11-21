package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.world.server.ServerWorld;
public interface SpongeHeights{
    int min(ServerWorld world);
    int max(ServerWorld world);
}
