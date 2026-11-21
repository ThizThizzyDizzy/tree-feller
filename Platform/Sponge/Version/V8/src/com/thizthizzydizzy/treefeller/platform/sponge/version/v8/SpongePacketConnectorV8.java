package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.io.IOException;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.api.effect.particle.ParticleType;
import org.spongepowered.api.effect.sound.SoundType;
import org.spongepowered.api.item.ItemType;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.*;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import org.spongepowered.api.registry.RegistryTypes;
/** Minecraft 1.16.5 through 1.19.2 wire formats. */
public final class SpongePacketConnectorV8 implements SpongePacketConnector{
    private static final Field CHANNEL;
    static{try{CHANNEL=Connection.class.getDeclaredField("channel");CHANNEL.setAccessible(true);}catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}}
    @Override public Iterable<?> unpack(Object packets){return (Iterable<?>)packets;}
    @Override public Channel channel(org.spongepowered.api.entity.living.player.server.ServerPlayer player){try{return (Channel)CHANNEL.get(((ServerPlayer)player).connection.connection);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}}
    @Override public void observe(Object value,SpongePacketObserver observer){
        String type=value.getClass().getSimpleName();
        if(!type.equals("ClientboundSetTitlesPacket")&&!type.equals("ClientboundChatPacket")&&!type.equals("ClientboundSystemChatPacket")&&!type.equals("ClientboundSetActionBarTextPacket")&&!type.equals("ClientboundLevelParticlesPacket")&&!type.equals("ClientboundSoundPacket"))return;
        FriendlyByteBuf data=new FriendlyByteBuf(Unpooled.buffer());
        try{
            ((Packet<?>)value).write(data);
            if(type.equals("ClientboundSetTitlesPacket")){if(data.readVarInt()==2)observer.message(new MessageObservation(true,data.readComponent().getString()));return;}
            if(type.equals("ClientboundChatPacket")||type.equals("ClientboundSystemChatPacket")||type.equals("ClientboundSetActionBarTextPacket")){
                String text=data.readComponent().getString();
                boolean actionbar=type.equals("ClientboundSetActionBarTextPacket")||(type.equals("ClientboundChatPacket")?data.readUnsignedByte()==2:data.readBoolean());
                observer.message(new MessageObservation(actionbar,text));return;
            }
            if(type.equals("ClientboundLevelParticlesPacket")){
                int id=SpongeVersions.varintParticles?data.readVarInt():data.readInt();data.readBoolean();double x=data.readDouble(),y=data.readDouble(),z=data.readDouble();
                double dx=data.readFloat(),dy=data.readFloat(),dz=data.readFloat(),speed=data.readFloat();int count=data.readInt();
                ParticleType particle=(ParticleType)(Object)Registry.PARTICLE_TYPE.byId(id);
                String name=RegistryTypes.PARTICLE_TYPE.get().valueKey(particle).formatted(),description=name;
                double r=Double.NaN,g=Double.NaN,b=Double.NaN,size=Double.NaN;
                if(name.equals("minecraft:dust")){r=data.readFloat();g=data.readFloat();b=data.readFloat();size=data.readFloat();}
                else if(name.equals("minecraft:item")){ItemStack item=data.readItem();description+=" "+SpongeMaterials.name((ItemType)(Object)item.getItem());}
                else if(name.equals("minecraft:block")||name.equals("minecraft:falling_dust"))description+=" "+Block.stateById(data.readVarInt());
                observer.particle(new ParticleObservation(x,y,z,dx,dy,dz,speed,count,description,r,g,b,size));return;
            }
            SoundType sound=(SoundType)(Object)Registry.SOUND_EVENT.byId(data.readVarInt());
            int category=data.readVarInt();double x=data.readInt()/8d,y=data.readInt()/8d,z=data.readInt()/8d,volume=data.readFloat(),pitch=data.readFloat();
            observer.sound(new SoundObservation(x,y,z,volume,pitch,RegistryTypes.SOUND_TYPE.get().valueKey(sound).formatted(),SoundSource.values()[category].name()));
        }catch(IOException ex){throw new IllegalStateException("Cannot decode Sponge output",ex);}finally{data.release();}
    }
}
