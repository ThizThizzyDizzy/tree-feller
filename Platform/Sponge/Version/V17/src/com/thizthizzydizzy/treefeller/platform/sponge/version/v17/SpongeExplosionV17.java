package com.thizthizzydizzy.treefeller.platform.sponge.version.v17;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeExplosion;
import org.spongepowered.api.world.server.ServerLocation;
import org.spongepowered.api.world.explosion.Explosion;
import org.spongepowered.api.world.explosion.ExplosionBlockInteractions;
public final class SpongeExplosionV17 implements SpongeExplosion{
    @Override public Explosion create(ServerLocation location,float power,boolean fire){return Explosion.builder().location(location).radius(power).canCauseFire(fire).blockInteraction(ExplosionBlockInteractions.DESTROY.get()).shouldDamageEntities(true).build();}
}
