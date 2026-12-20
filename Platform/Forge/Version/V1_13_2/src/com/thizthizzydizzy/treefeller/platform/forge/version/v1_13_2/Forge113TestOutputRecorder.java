package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MarkerObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.TestOutputRecorder;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityArmorStand;
public final class Forge113TestOutputRecorder implements TestOutputRecorder{
    private static final Set<Forge113TestOutputRecorder> ACTIVE_RECORDERS = ConcurrentHashMap.newKeySet();
    private static final class TrackedMarker{
        final EntityArmorStand stand;
        final boolean permanent;
        TrackedMarker(EntityArmorStand stand, boolean permanent){this.stand = stand; this.permanent = permanent;}
    }
    public static boolean hasActiveRecorder(){return !ACTIVE_RECORDERS.isEmpty();}
    public static void onExplosion(WorldServer level, double x, double y, double z, int blocks){
        for(Forge113TestOutputRecorder recorder : ACTIVE_RECORDERS){
            if(recorder.level==level)recorder.explosions.add(new ExplosionObservation(x, y, z, blocks));
        }
    }
    static void onMarkerSpawned(WorldServer level, EntityArmorStand stand, boolean permanent){
        for(Forge113TestOutputRecorder recorder : ACTIVE_RECORDERS){
            if(recorder.level==level)recorder.trackedMarkers.put(Forge113Ops.entityUuid(stand), new TrackedMarker(stand, permanent));
        }
    }
    private final WorldServer level;
    private final Channel channel;
    private final String handlerName;
    private final Map<UUID, TrackedMarker> trackedMarkers = new LinkedHashMap<>();
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    private volatile Throwable observationError;
    private final Forge113Ops.PacketSink sink = new Forge113Ops.PacketSink(){
        @Override public void message(MessageObservation msg){messages.add(msg);}
        @Override public void particle(ParticleObservation particle){particles.add(particle);}
        @Override public void sound(SoundObservation sound){sounds.add(sound);}
        @Override public void explosion(ExplosionObservation explosion){explosions.add(explosion);}
    };
    Forge113TestOutputRecorder(EntityPlayerMP player){
        this.level = Forge113Ops.playerWorld(player);
        ACTIVE_RECORDERS.add(this);
        this.channel = Forge113Ops.channel(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
        if(channel!=null && channel.pipeline().get("packet_handler")!=null){
            channel.pipeline().addBefore("packet_handler", handlerName, new ChannelOutboundHandlerAdapter(){
                @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception{
                    try{
                        Forge113Ops.observePacket(msg, sink);
                    }catch(Throwable t){
                        if(observationError==null)observationError = t;
                    }finally{
                        super.write(ctx, msg, promise);
                    }
                }
            });
        }
    }
    private void checkError(){
        if(observationError!=null)throw new IllegalStateException("Packet observation failed", observationError);
    }
    @Override public List<MessageObservation> messages(){checkError(); return new ArrayList<>(messages);}
    @Override public List<ParticleObservation> particles(){checkError(); return new ArrayList<>(particles);}
    @Override public List<SoundObservation> sounds(){checkError(); return new ArrayList<>(sounds);}
    @Override public List<ExplosionObservation> explosions(){checkError(); return new ArrayList<>(explosions);}
    @Override public List<MarkerObservation> markers(){
        checkError();
        List<MarkerObservation> result = new ArrayList<>();
        for(TrackedMarker entry : trackedMarkers.values()){
            EntityArmorStand stand = entry.stand;
            boolean alive = !Forge113Ops.isEntityRemoved(stand) && stand.func_70089_S();
            Set<String> tags = new HashSet<>(Forge113Ops.entityTags(stand));
            result.add(new MarkerObservation(Forge113Ops.entityX(stand), Forge113Ops.entityY(stand), Forge113Ops.entityZ(stand),
                    entry.permanent, alive, stand.func_82150_aj(), stand.func_190530_aW(), !stand.func_189652_ae(), Forge113Ops.isArmorStandMarker(stand),
                    Collections.unmodifiableSet(tags)));
        }
        return result;
    }
    @Override public void close(){
        ACTIVE_RECORDERS.remove(this);
        if(channel!=null && channel.pipeline().get(handlerName)!=null){
            channel.pipeline().remove(handlerName);
        }
        for(TrackedMarker entry : trackedMarkers.values()){
            if(!Forge113Ops.isEntityRemoved(entry.stand))entry.stand.func_70106_y();
        }
        trackedMarkers.clear();
    }
}
