package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import java.util.concurrent.CopyOnWriteArrayList;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.world.ExplosionEvent;
final class SpongeTestOutputRecorder implements TestOutputRecorder,SpongePacketObserver{
    final ServerPlayer player;
    final ChannelPipeline pipeline;
    final String handler="treefeller-output-"+UUID.randomUUID();
    volatile RuntimeException failure;
    final List<MessageObservation> messages=new CopyOnWriteArrayList<>();
    final List<ParticleObservation> particles=new CopyOnWriteArrayList<>();
    final List<SoundObservation> sounds=new CopyOnWriteArrayList<>();
    final List<ExplosionObservation> explosions=new CopyOnWriteArrayList<>();
    final List<Entity> markers=new CopyOnWriteArrayList<>();
    final EventListener<SpawnEntityEvent> spawns;
    final EventListener<ExplosionEvent.Detonate> detonations;
    SpongeTestOutputRecorder(ServerPlayer player){
        this.player=player;
        SpongePacketConnector packets=SpongeVersions.packets();pipeline=packets.channel(player).pipeline();
        pipeline.addBefore("packet_handler",handler,new ChannelOutboundHandlerAdapter(){
            @Override public void write(ChannelHandlerContext context,Object packet,ChannelPromise promise) throws Exception{
                try{packets.observe(packet,SpongeTestOutputRecorder.this);}catch(RuntimeException|LinkageError ex){failure=new IllegalStateException("Cannot observe Sponge client output: "+ex,ex);}
                super.write(context,packet,promise);
            }
        });
        spawns=event -> {if(!event.isCancelled())for(Entity e:event.entities())if(e.type()==EntityTypes.ARMOR_STAND.get()&&e.world()==player.world()){if(!markers.contains(e))markers.add(e);}};
        detonations=event -> {Vector3d p=event.explosion().serverLocation().position();explosions.add(new ExplosionObservation(p.x(),p.y(),p.z(),event.affectedLocations().size()));};
        SpongeListeners.register(SpawnEntityEvent.class,spawns);
        SpongeListeners.register(ExplosionEvent.Detonate.class,detonations);
    }
    @Override public void message(MessageObservation value){messages.add(value);}
    @Override public void particle(ParticleObservation value){particles.add(value);}
    @Override public void sound(SoundObservation value){sounds.add(value);}
    private void check(){if(failure!=null)throw failure;}
    @Override public List<MessageObservation> messages(){check();return new ArrayList<>(messages);}
    @Override public List<ParticleObservation> particles(){check();return new ArrayList<>(particles);}
    @Override public List<SoundObservation> sounds(){check();return new ArrayList<>(sounds);}
    @Override public List<ExplosionObservation> explosions(){return new ArrayList<>(explosions);}
    @Override public List<MarkerObservation> markers(){List<MarkerObservation> result=new CopyOnWriteArrayList<>();for(Entity e:markers){Vector3d p=e.serverLocation().position();result.add(new MarkerObservation(p.x(),p.y(),p.z(),!e.isRemoved(),!e.isRemoved(),e.get(Keys.IS_INVISIBLE).orElse(false),e.get(Keys.INVULNERABLE).orElse(false),e.get(Keys.IS_GRAVITY_AFFECTED).orElse(true),e.get(Keys.HAS_MARKER).orElse(false),new HashSet<>(e.get(Keys.SCOREBOARD_TAGS).get())));}return result;}
    @Override public void close(){if(pipeline.get(handler)!=null)pipeline.remove(handler);Sponge.eventManager().unregisterListeners(spawns);Sponge.eventManager().unregisterListeners(detonations);markers.forEach(Entity::remove);}
}
