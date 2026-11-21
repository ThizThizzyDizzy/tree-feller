package com.thizthizzydizzy.treefeller.platform.sponge.version.v17;
import org.joml.Vector3f;
import java.util.function.Function;
import org.spongepowered.api.effect.particle.ParticleType;
import org.spongepowered.api.effect.sound.SoundType;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.item.ItemType;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.*;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongePacketConnector;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongePacketObserver;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import org.spongepowered.api.Sponge;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import org.spongepowered.api.registry.RegistryTypes;
/** Direct native packet observations for Minecraft 1.19.3 and newer. */
public final class SpongePacketConnectorV17 implements SpongePacketConnector{
    private static final Field CHANNEL,LISTENER,CONNECTION;
    private static final Function<Object,String> ACTIONBAR_TEXT=actionbarText();
    private static final Function<Object,String> ITEM_NAME=itemName();
    private static Function<Object,String> itemName(){
        boolean template=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("26.1",true).match(Sponge.platform().minecraftVersion().name());
        if(!template)return particle -> RegistryTypes.ITEM_TYPE.get().valueKey((ItemType)(Object)((ItemParticleOption)particle).getItem().getItem()).formatted();
        try{return (Function<Object,String>)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v26.SpongeParticleItemV26").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Minecraft 26 Sponge item particle decoder",ex);}
    }
    private static Function<Object,String> actionbarText(){
        boolean record=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.20.5",true).match(Sponge.platform().minecraftVersion().name());
        if(record)return packet -> ((ClientboundSetActionBarTextPacket)packet).text().getString();
        try{return (Function<Object,String>)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v9.SpongeActionbarV9").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge actionbar decoder",ex);}
    }
    static{
        try{
            CHANNEL=Connection.class.getDeclaredField("channel");CHANNEL.setAccessible(true);
            LISTENER=Class.forName("net.minecraft.server.level.ServerPlayer").getField("connection");
            String owner=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("ServerGamePacketListenerImpl").atVersion("1.20.2","ServerCommonPacketListenerImpl").match(Sponge.platform().minecraftVersion().name());
            CONNECTION=Class.forName("net.minecraft.server.network."+owner).getDeclaredField("connection");CONNECTION.setAccessible(true);
        }catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}
    }
    @Override public Iterable<?> unpack(Object packets){return packets instanceof Iterable?(Iterable<?>)packets:((ClientboundBundlePacket)packets).subPackets();}
    @Override public Channel channel(ServerPlayer player){try{return (Channel)CHANNEL.get(CONNECTION.get(LISTENER.get(player)));}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}}
    @Override public void observe(Object value,SpongePacketObserver observer){
        if(value.getClass().getSimpleName().equals("ClientboundBundlePacket")){for(Object child:((ClientboundBundlePacket)value).subPackets())observe(child,observer);return;}
        if(value instanceof ClientboundSystemChatPacket){ClientboundSystemChatPacket packet=(ClientboundSystemChatPacket)value;observer.message(new MessageObservation(packet.overlay(),packet.content().getString()));return;}
        if(value instanceof ClientboundSetActionBarTextPacket){observer.message(new MessageObservation(true,ACTIONBAR_TEXT.apply(value)));return;}
        if(value instanceof ClientboundSoundPacket){ClientboundSoundPacket packet=(ClientboundSoundPacket)value;
            SoundType sound=(SoundType)(Object)packet.getSound().value();
            observer.sound(new SoundObservation(packet.getX(),packet.getY(),packet.getZ(),packet.getVolume(),packet.getPitch(),RegistryTypes.SOUND_TYPE.get().valueKey(sound).formatted(),packet.getSource().name()));return;
        }
        if(value instanceof ClientboundLevelParticlesPacket){ClientboundLevelParticlesPacket packet=(ClientboundLevelParticlesPacket)value;ParticleOptions particle=packet.getParticle();
            String description=RegistryTypes.PARTICLE_TYPE.get().valueKey((ParticleType)(Object)particle.getType()).formatted();
            double r=Double.NaN,g=Double.NaN,b=Double.NaN,size=Double.NaN;
            if(particle instanceof DustParticleOptions){DustParticleOptions dust=(DustParticleOptions)particle;Vector3f color=dust.getColor();r=color.x();g=color.y();b=color.z();size=dust.getScale();}
            if(particle instanceof ItemParticleOption)description+=" "+ITEM_NAME.apply(particle);
            if(particle instanceof BlockParticleOption)description+=" "+((BlockParticleOption)particle).getState();
            observer.particle(new ParticleObservation(packet.getX(),packet.getY(),packet.getZ(),packet.getXDist(),packet.getYDist(),packet.getZDist(),packet.getMaxSpeed(),packet.getCount(),description,r,g,b,size));
        }
    }
}
