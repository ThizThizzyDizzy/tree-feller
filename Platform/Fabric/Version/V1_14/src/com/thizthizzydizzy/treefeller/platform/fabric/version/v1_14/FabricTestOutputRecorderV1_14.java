package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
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
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1531;
import net.minecraft.class_2645;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
public final class FabricTestOutputRecorderV1_14 implements TestOutputRecorder{
    private static final Set<FabricTestOutputRecorderV1_14> ACTIVE_RECORDERS = ConcurrentHashMap.newKeySet();
    private static final class TrackedMarker{
        final class_1531 stand;
        final boolean permanent;
        TrackedMarker(class_1531 stand, boolean permanent){this.stand = stand; this.permanent = permanent;}
    }
    private static final class RecordedExplosion{
        final double x, y, z;
        final int blocks;
        RecordedExplosion(double x, double y, double z, int blocks){this.x = x; this.y = y; this.z = z; this.blocks = blocks;}
    }
    public static boolean hasActiveRecorder(){return !ACTIVE_RECORDERS.isEmpty();}
    public static void onExplosion(class_3218 world, double x, double y, double z, int blocks){
        for(FabricTestOutputRecorderV1_14 recorder : ACTIVE_RECORDERS){
            if(recorder.world!=world)continue;
            FallVector p = IntermediaryVersions.player.entityPos(recorder.player);
            double dx = p.x-x, dy = p.y-y, dz = p.z-z;
            if(dx*dx + dy*dy + dz*dz <= 4096.0){
                recorder.recordedExplosions.add(new RecordedExplosion(x, y, z, blocks));
            }
        }
    }
    static void onMarkerSpawned(class_3218 world, class_1531 stand, boolean permanent){
        for(FabricTestOutputRecorderV1_14 recorder : ACTIVE_RECORDERS){
            if(recorder.world==world)recorder.trackedMarkers.put(stand.method_5667(), new TrackedMarker(stand, permanent));
        }
    }
    private final class_3222 player;
    private final class_3218 world;
    private final Channel channel;
    private final String handlerName;
    private final Map<UUID, TrackedMarker> trackedMarkers = new LinkedHashMap<>();
    private final List<RecordedExplosion> recordedExplosions = new CopyOnWriteArrayList<>();
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    private volatile int menuCloses;
    private volatile Throwable observationError;
    private final IntermediaryPlayerOps.PacketSink sink = new IntermediaryPlayerOps.PacketSink(){
        @Override public void message(MessageObservation msg){messages.add(msg);}
        @Override public void particle(ParticleObservation particle){particles.add(particle);}
        @Override public void sound(SoundObservation sound){sounds.add(sound);}
        @Override public void explosion(ExplosionObservation explosion){explosions.add(explosion);}
    };
    FabricTestOutputRecorderV1_14(class_3222 player){
        this.player = player;
        this.world = IntermediaryVersions.player.playerWorld(player);
        ACTIVE_RECORDERS.add(this);
        this.channel = IntermediaryVersions.player.channel(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
        if(channel!=null && channel.pipeline().get("packet_handler")!=null){
            channel.pipeline().addBefore("packet_handler", handlerName, new ChannelOutboundHandlerAdapter(){
                @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception{
                    try{
                        if(msg instanceof class_2645)menuCloses++;
                        IntermediaryVersions.player.observePacket(msg, sink);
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
    @Override public OptionalInt menuCloses(){checkError(); return OptionalInt.of(menuCloses);}
    @Override public List<MessageObservation> messages(){checkError(); return new ArrayList<>(messages);}
    @Override public List<ParticleObservation> particles(){checkError(); return new ArrayList<>(particles);}
    @Override public List<SoundObservation> sounds(){checkError(); return new ArrayList<>(sounds);}
    @Override public List<ExplosionObservation> explosions(){
        checkError();
        List<ExplosionObservation> result = new ArrayList<>(explosions.size());
        for(int i = 0; i<explosions.size(); i++){
            ExplosionObservation obs = explosions.get(i);
            if(obs.blocks<0){
                RecordedExplosion matched = matchExplosion(obs.x, obs.y, obs.z);
                if(matched!=null){
                    obs = new ExplosionObservation(obs.x, obs.y, obs.z, matched.blocks);
                    explosions.set(i, obs);
                }else{
                    obs = new ExplosionObservation(obs.x, obs.y, obs.z, 0);
                }
            }
            result.add(obs);
        }
        return result;
    }
    private RecordedExplosion matchExplosion(double x, double y, double z){
        for(Iterator<RecordedExplosion> it = recordedExplosions.iterator(); it.hasNext(); ){
            RecordedExplosion rec = it.next();
            if(Math.abs(rec.x-x)<1e-3 && Math.abs(rec.y-y)<1e-3 && Math.abs(rec.z-z)<1e-3){
                recordedExplosions.remove(rec);
                return rec;
            }
        }
        return null;
    }
    @Override public List<MarkerObservation> markers(){
        checkError();
        List<MarkerObservation> result = new ArrayList<>();
        for(TrackedMarker entry : trackedMarkers.values()){
            class_1531 stand = entry.stand;
            boolean alive = !IntermediaryVersions.player.isEntityRemoved(stand);
            FallVector p = IntermediaryVersions.player.entityPos(stand);
            Set<String> tags = new HashSet<>(stand.method_5752());
            result.add(new MarkerObservation(p.x, p.y, p.z, entry.permanent, alive,
                    stand.method_5767(),
                    IntermediaryVersions.player.isArmorStandInvulnerable(stand),
                    !IntermediaryVersions.player.isArmorStandNoGravity(stand),
                    IntermediaryVersions.player.isArmorStandMarker(stand),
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
            if(!IntermediaryVersions.player.isEntityRemoved(entry.stand))IntermediaryVersions.player.removeEntity(entry.stand);
        }
        trackedMarkers.clear();
        recordedExplosions.clear();
    }
}
