package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
public final class MojangTestOutputRecorder implements TestOutputRecorder{
    private static final Set<MojangTestOutputRecorder> ACTIVE_RECORDERS = ConcurrentHashMap.newKeySet();
    private static final class TrackedMarker{
        final ArmorStand stand;
        final boolean permanent;
        TrackedMarker(ArmorStand stand, boolean permanent){this.stand = stand; this.permanent = permanent;}
    }
    public static boolean hasActiveRecorder(){return !ACTIVE_RECORDERS.isEmpty();}
    public static void onExplosion(ServerLevel level, double x, double y, double z, int blocks){
        for(MojangTestOutputRecorder recorder : ACTIVE_RECORDERS){
            if(recorder.level==level)recorder.explosions.add(new ExplosionObservation(x, y, z, blocks));
        }
    }
    static void onMarkerSpawned(ServerLevel level, ArmorStand stand, boolean permanent){
        for(MojangTestOutputRecorder recorder : ACTIVE_RECORDERS){
            if(recorder.level==level)recorder.trackedMarkers.put(stand.getUUID(), new TrackedMarker(stand, permanent));
        }
    }
    private final ServerLevel level;
    private final Channel channel;
    private final String handlerName;
    private final Map<UUID, TrackedMarker> trackedMarkers = new LinkedHashMap<>();
    private final List<MessageObservation> messages = new CopyOnWriteArrayList<>();
    private final List<ParticleObservation> particles = new CopyOnWriteArrayList<>();
    private final List<SoundObservation> sounds = new CopyOnWriteArrayList<>();
    private final List<ExplosionObservation> explosions = new CopyOnWriteArrayList<>();
    private volatile int menuCloses;
    private volatile Throwable observationError;
    private final MojangPlayerOps.PacketSink sink = new MojangPlayerOps.PacketSink(){
        @Override public void message(MessageObservation msg){messages.add(msg);}
        @Override public void particle(ParticleObservation particle){particles.add(particle);}
        @Override public void sound(SoundObservation sound){sounds.add(sound);}
        @Override public void explosion(ExplosionObservation explosion){explosions.add(explosion);}
    };
    MojangTestOutputRecorder(ServerPlayer player){
        this.level = MojangVersions.player.playerWorld(player);
        ACTIVE_RECORDERS.add(this);
        this.channel = MojangVersions.player.channel(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
        if(channel!=null && channel.pipeline().get("packet_handler")!=null){
            channel.pipeline().addBefore("packet_handler", handlerName, new ChannelOutboundHandlerAdapter(){
                @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception{
                    try{
                        if(msg instanceof ClientboundContainerClosePacket)menuCloses++;
                        MojangVersions.player.observePacket(msg, sink);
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
    @Override public List<ExplosionObservation> explosions(){checkError(); return new ArrayList<>(explosions);}
    @Override public List<MarkerObservation> markers(){
        checkError();
        List<MarkerObservation> result = new ArrayList<>();
        for(TrackedMarker entry : trackedMarkers.values()){
            ArmorStand stand = entry.stand;
            boolean alive = !stand.isRemoved() && stand.isAlive();
            Set<String> tags = new HashSet<>(MojangVersions.player.entityTags(stand));
            result.add(new MarkerObservation(stand.getX(), stand.getY(), stand.getZ(),
                    entry.permanent, alive, stand.isInvisible(), stand.isInvulnerable(), !stand.isNoGravity(), MojangVersions.player.isArmorStandMarker(stand),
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
            if(!entry.stand.isRemoved())entry.stand.discard();
        }
        trackedMarkers.clear();
    }
}
