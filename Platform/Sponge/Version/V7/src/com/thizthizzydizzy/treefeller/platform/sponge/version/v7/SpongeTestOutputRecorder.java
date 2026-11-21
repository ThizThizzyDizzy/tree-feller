package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.flowpowered.math.vector.Vector3d;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import java.util.concurrent.CopyOnWriteArrayList;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.world.ExplosionEvent;
final class SpongeTestOutputRecorder implements TestOutputRecorder{
    final Player player;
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
    SpongeTestOutputRecorder(Player player){
        this.player=player;
        pipeline=SpongeNativePackets.channel(player).pipeline();
        pipeline.addBefore("packet_handler",handler,new ChannelOutboundHandlerAdapter(){
            @Override public void write(ChannelHandlerContext context,Object packet,ChannelPromise promise) throws Exception{
                try{SpongeNativePackets.observe(packet,SpongeTestOutputRecorder.this);}catch(RuntimeException ex){failure=ex;}
                super.write(context,packet,promise);
            }
        });
        spawns=event -> {if(!event.isCancelled())for(Entity e:event.getEntities())if(e.getType()==EntityTypes.ARMOR_STAND&&e.getWorld()==player.getWorld()){if(!markers.contains(e))markers.add(e);}};
        detonations=event -> {Vector3d p=event.getExplosion().getLocation().getPosition();explosions.add(new ExplosionObservation(p.getX(),p.getY(),p.getZ(),event.getAffectedLocations().size()));};
        Sponge.getEventManager().registerListener(TreeFellerSponge.instance,SpawnEntityEvent.class,spawns);
        Sponge.getEventManager().registerListener(TreeFellerSponge.instance,ExplosionEvent.Detonate.class,detonations);
    }
    private void check(){if(failure!=null)throw failure;}
    @Override public List<MessageObservation> messages(){check();return new ArrayList<>(messages);}
    @Override public List<ParticleObservation> particles(){check();return new ArrayList<>(particles);}
    @Override public List<SoundObservation> sounds(){check();return new ArrayList<>(sounds);}
    @Override public List<ExplosionObservation> explosions(){return new ArrayList<>(explosions);}
    @Override public List<MarkerObservation> markers(){List<MarkerObservation> result=new CopyOnWriteArrayList<>();for(Entity e:markers){Vector3d p=e.getLocation().getPosition();result.add(new MarkerObservation(p.getX(),p.getY(),p.getZ(),!e.isRemoved(),!e.isRemoved(),e.get(Keys.INVISIBLE).orElse(false),e.get(Keys.INVULNERABLE).orElse(false),e.get(Keys.HAS_GRAVITY).orElse(true),e.get(Keys.ARMOR_STAND_MARKER).orElse(false),new HashSet<>(e.getTags())));}return result;}
    @Override public void close(){if(pipeline.get(handler)!=null)pipeline.remove(handler);Sponge.getEventManager().unregisterListeners(spawns);Sponge.getEventManager().unregisterListeners(detonations);markers.forEach(Entity::remove);}
}
