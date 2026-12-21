package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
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
import java.lang.reflect.Field;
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
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.joml.Vector3f;
final class FabricTestOutputRecorderV26 implements TestOutputRecorder{
    private static final Field CONNECTION_FIELD;
    private static final Field CHANNEL_FIELD;
    static{
        try{
            CONNECTION_FIELD = ServerCommonPacketListenerImpl.class.getDeclaredField("connection");
            CONNECTION_FIELD.setAccessible(true);
            CHANNEL_FIELD = Connection.class.getDeclaredField("channel");
            CHANNEL_FIELD.setAccessible(true);
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    private static final Set<FabricTestOutputRecorderV26> ACTIVE_RECORDERS = ConcurrentHashMap.newKeySet();
    private static final class TrackedMarker{
        final ArmorStand stand;
        final boolean permanent;
        TrackedMarker(ArmorStand stand, boolean permanent){this.stand = stand; this.permanent = permanent;}
    }
    static void onMarkerSpawned(ServerLevel level, ArmorStand stand, boolean permanent){
        for(FabricTestOutputRecorderV26 recorder : ACTIVE_RECORDERS){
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
    FabricTestOutputRecorderV26(ServerPlayer player){
        this.level = player.level();
        ACTIVE_RECORDERS.add(this);
        this.channel = channelOf(player);
        this.handlerName = "treefeller_test_recorder_"+UUID.randomUUID();
        if(channel!=null && channel.pipeline().get("packet_handler")!=null){
            channel.pipeline().addBefore("packet_handler", handlerName, new ChannelOutboundHandlerAdapter(){
                @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception{
                    try{
                        observe(msg);
                    }catch(Throwable t){
                        if(observationError==null)observationError = t;
                    }finally{
                        super.write(ctx, msg, promise);
                    }
                }
            });
        }
    }
    private static Channel channelOf(ServerPlayer player){
        try{
            Connection connection = (Connection)CONNECTION_FIELD.get(player.connection);
            return (Channel)CHANNEL_FIELD.get(connection);
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
    }
    private void observe(Object value){
        if(value instanceof ClientboundBundlePacket){
            for(Object sub : ((ClientboundBundlePacket)value).subPackets())observe(sub);
            return;
        }
        if(value instanceof ClientboundContainerClosePacket){
            menuCloses++;
            return;
        }
        if(value instanceof ClientboundSystemChatPacket){
            ClientboundSystemChatPacket packet = (ClientboundSystemChatPacket)value;
            messages.add(new MessageObservation(packet.overlay(), packet.content().getString()));
            return;
        }
        if(value instanceof ClientboundSetActionBarTextPacket){
            ClientboundSetActionBarTextPacket packet = (ClientboundSetActionBarTextPacket)value;
            messages.add(new MessageObservation(true, packet.text().getString()));
            return;
        }
        if(value instanceof ClientboundSoundPacket){
            ClientboundSoundPacket packet = (ClientboundSoundPacket)value;
            Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(packet.getSound().value());
            String soundName = id==null ? packet.getSound().unwrapKey().map(k -> k.identifier().toString()).orElse("") : id.toString();
            sounds.add(new SoundObservation(packet.getX(), packet.getY(), packet.getZ(), packet.getVolume(), packet.getPitch(), soundName, packet.getSource().name()));
            return;
        }
        if(value instanceof ClientboundLevelParticlesPacket){
            ClientboundLevelParticlesPacket packet = (ClientboundLevelParticlesPacket)value;
            ParticleOptions particle = packet.getParticle();
            Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType());
            String description = id==null ? "" : id.toString();
            double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
            if(particle instanceof DustParticleOptions){
                DustParticleOptions dust = (DustParticleOptions)particle;
                Vector3f color = dust.getColor();
                r = color.x(); g = color.y(); b = color.z(); size = dust.getScale();
            }else if(particle instanceof ItemParticleOption){
                ItemParticleOption item = (ItemParticleOption)particle;
                description += " "+FabricMaterialsV26.name(item.getItem().item().value());
            }else if(particle instanceof BlockParticleOption){
                BlockParticleOption block = (BlockParticleOption)particle;
                description += " "+block.getState();
            }
            particles.add(new ParticleObservation(packet.getX(), packet.getY(), packet.getZ(),
                    packet.getXDist(), packet.getYDist(), packet.getZDist(), packet.getMaxSpeed(), packet.getCount(),
                    description, r, g, b, size));
            return;
        }
        if(value instanceof ClientboundExplodePacket){
            ClientboundExplodePacket packet = (ClientboundExplodePacket)value;
            explosions.add(new ExplosionObservation(packet.center().x, packet.center().y, packet.center().z, packet.blockCount()));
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
            Set<String> tags = new HashSet<>(stand.entityTags());
            result.add(new MarkerObservation(stand.getX(), stand.getY(), stand.getZ(),
                    entry.permanent, alive, stand.isInvisible(), stand.isInvulnerable(), !stand.isNoGravity(), stand.isMarker(),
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
