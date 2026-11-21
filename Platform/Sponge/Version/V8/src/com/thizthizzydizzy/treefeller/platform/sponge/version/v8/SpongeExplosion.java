package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.world.server.ServerLocation;
import org.spongepowered.api.world.explosion.Explosion;
public interface SpongeExplosion{
    Explosion create(ServerLocation location,float power,boolean fire);
}
