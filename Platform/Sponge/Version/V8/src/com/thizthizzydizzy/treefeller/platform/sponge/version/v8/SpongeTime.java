package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.world.server.ServerWorld;
public interface SpongeTime{
    long time(ServerWorld world);
    void time(ServerWorld world,long ticks);
    boolean cycling(ServerWorld world);
    void cycling(ServerWorld world,boolean enabled);
}
