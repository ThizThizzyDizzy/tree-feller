package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.util.Ticks;
import org.spongepowered.api.util.MinecraftDayTime;
import org.spongepowered.api.world.server.ServerWorld;
final class SpongeTimeV8 implements SpongeTime{
    @Override public long time(ServerWorld world){return world.properties().dayTime().asTicks().ticks();}
    @Override public void time(ServerWorld world,long ticks){world.properties().setDayTime(MinecraftDayTime.of(Sponge.server(),Ticks.of(ticks)));}
    @Override public boolean cycling(ServerWorld world){return world.properties().gameRule(SpongeVersions.gameRule(false));}
    @Override public void cycling(ServerWorld world,boolean enabled){world.properties().setGameRule(SpongeVersions.gameRule(false),enabled);}
}
