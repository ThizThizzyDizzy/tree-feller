package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.item.ItemType;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.api.entity.living.player.Player;
/** Fixed 1.12.2 wire protocol adapter; no reflective version probing. */
final class SpongeNativePackets{
    private static final Field CHANNEL;
    static{
        try{CHANNEL=NetworkManager.class.getDeclaredField("field_150746_k");CHANNEL.setAccessible(true);}
        catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}
    }
    static Channel channel(Player player){
        try{return (Channel)CHANNEL.get(((EntityPlayerMP)player).field_71135_a.field_147371_a);}
        catch(IllegalAccessException ex){throw new IllegalStateException("Cannot access Sponge 1.12.2 channel",ex);}
    }
    static void observe(Object value,SpongeTestOutputRecorder observer){
        if(!(value instanceof SPacketTitle)&&!(value instanceof SPacketChat)&&!(value instanceof SPacketParticles)&&!(value instanceof SPacketSoundEffect))return;
        PacketBuffer buffer=new PacketBuffer(Unpooled.buffer());
        try{
            ((Packet<?>)value).func_148840_b(buffer);
            if(value instanceof SPacketTitle){if(buffer.func_150792_a()==2)observer.messages.add(new MessageObservation(true,TextFormatting.func_110646_a(buffer.func_179258_d().func_150260_c())));}
            else if(value instanceof SPacketChat){
                ITextComponent text=buffer.func_179258_d();int type=buffer.readUnsignedByte();observer.messages.add(new MessageObservation(type==2,TextFormatting.func_110646_a(text.func_150260_c())));
            }else if(value instanceof SPacketParticles){
                EnumParticleTypes particle=EnumParticleTypes.func_179342_a(buffer.readInt());buffer.readBoolean();
                double x=buffer.readFloat(),y=buffer.readFloat(),z=buffer.readFloat(),dx=buffer.readFloat(),dy=buffer.readFloat(),dz=buffer.readFloat(),speed=buffer.readFloat();int count=buffer.readInt();
                String data="minecraft:"+particle.func_179346_b();
                if(particle==EnumParticleTypes.ITEM_CRACK){int id=buffer.func_150792_a();data+=" "+((ItemType)(Object)Item.func_150899_d(id)).getId();}
                else if(particle==EnumParticleTypes.BLOCK_CRACK||particle==EnumParticleTypes.BLOCK_DUST){BlockState state=(BlockState)Block.func_176220_d(buffer.func_150792_a());data+=" minecraft:"+SpongeMaterials.name(state)+" "+state.getId();}
                boolean dust=particle==EnumParticleTypes.REDSTONE;
                observer.particles.add(new ParticleObservation(x,y,z,dx,dy,dz,speed,count,data,dust?dx:0,dust?dy:0,dust?dz:0,1));
            }else{
                SoundEvent sound=SoundEvent.field_187505_a.func_148754_a(buffer.func_150792_a());int category=buffer.func_150792_a();
                double x=buffer.readInt()/8d,y=buffer.readInt()/8d,z=buffer.readInt()/8d;float volume=buffer.readFloat(),pitch=buffer.readFloat();
                observer.sounds.add(new SoundObservation(x,y,z,volume,pitch,SoundEvent.field_187505_a.func_177774_c(sound).toString().replace("block.note.","block.note_block."),SoundCategory.values()[category].name()));
            }
        }catch(IOException ex){throw new IllegalStateException("Could not decode Sponge 1.12.2 output",ex);}
        finally{buffer.release();}
    }
    private SpongeNativePackets(){}
}
