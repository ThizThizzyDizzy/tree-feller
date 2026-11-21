package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.world.server.ServerLocation;
import org.spongepowered.api.world.explosion.Explosion;
public final class SpongeExplosionV8 implements SpongeExplosion{
    @Override public Explosion create(ServerLocation location,float power,boolean fire){return Explosion.builder().location(location).radius(power).canCauseFire(fire).shouldBreakBlocks(true).shouldDamageEntities(true).build();}
}
