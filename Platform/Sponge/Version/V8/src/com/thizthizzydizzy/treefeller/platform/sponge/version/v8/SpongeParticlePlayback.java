package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.effect.particle.ParticleEffect;
import org.spongepowered.api.world.server.ServerWorld;
import org.spongepowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
/** Fixed Sponge native packet bindings preserve count zero and the particle speed field. */
final class SpongeParticlePlayback{
    static BiConsumer<ServerWorld,Vector3d> prepare(ParticleEffect effect,int count,float speed){
        try{
            boolean bundle=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21",true).match(Sponge.platform().minecraftVersion().name());
            Class<?> helper=Class.forName("org.spongepowered.common.effect.particle.SpongeParticleHelper");
            Method packets=bundle?helper.getMethod("createPacket",ParticleEffect.class,double.class,double.class,double.class):helper.getMethod("toPackets",ParticleEffect.class,Vector3d.class);
            Class<?> particle=Class.forName("net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket");
            Field maxSpeed=particle.getDeclaredField("maxSpeed"),quantity=particle.getDeclaredField("count");maxSpeed.setAccessible(true);quantity.setAccessible(true);
            SpongePacketConnector connector=SpongeVersions.packets();
            return (world,position) -> {
                try{
                    Object result=bundle?packets.invoke(null,effect,position.x(),position.y(),position.z()):packets.invoke(null,effect,position);
                    for(Object packet:connector.unpack(result)){
                        if(particle.isInstance(packet)){maxSpeed.setFloat(packet,speed);quantity.setInt(packet,count);}
                        world.players().forEach(player -> connector.channel(player).writeAndFlush(packet));
                    }
                }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot play Sponge particles",ex);}
            };
        }catch(ReflectiveOperationException ex){throw new IllegalArgumentException("Cannot prepare Sponge particles",ex);}
    }
    private SpongeParticlePlayback(){}
}
