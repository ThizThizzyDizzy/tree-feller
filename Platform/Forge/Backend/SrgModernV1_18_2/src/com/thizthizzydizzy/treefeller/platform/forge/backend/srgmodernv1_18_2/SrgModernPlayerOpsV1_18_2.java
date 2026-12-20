package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_18_2;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernVersions;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19.SrgModernPlayerOpsV1_19;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundChatPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
public class SrgModernPlayerOpsV1_18_2 extends SrgModernPlayerOpsV1_19{
    @Override protected Component literal(String text){return new TextComponent(text);}
    @Override public void sendMessage(ServerPlayer player, String message, boolean actionBar){
        player.m_5661_(literal(message), actionBar);
    }
    @Override public void sendBlockChange(ServerPlayer player, BlockPos pos, BlockState state){
        player.f_8906_.m_141995_(new ClientboundBlockUpdatePacket(pos, state));
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundChatPacket){
            ClientboundChatPacket packet = (ClientboundChatPacket)value;
            sink.message(new MessageObservation(packet.m_131840_()==ChatType.GAME_INFO, packet.m_131836_().getString()));
            return;
        }
        if(value instanceof ClientboundSetActionBarTextPacket){
            ClientboundSetActionBarTextPacket packet = (ClientboundSetActionBarTextPacket)value;
            sink.message(new MessageObservation(true, packet.m_179210_().getString()));
            return;
        }
        if(value instanceof ClientboundSoundPacket){
            ClientboundSoundPacket packet = (ClientboundSoundPacket)value;
            String soundName = SrgModernVersions.registries.soundId(packet.m_133455_());
            sink.sound(new SoundObservation(packet.m_133459_(), packet.m_133460_(), packet.m_133461_(), packet.m_133462_(), packet.m_133463_(), soundName, packet.m_133458_().name()));
            return;
        }
        if(value instanceof ClientboundLevelParticlesPacket){
            observeParticle((ClientboundLevelParticlesPacket)value, sink);
            return;
        }
        if(value instanceof ClientboundExplodePacket){
            observeExplosion((ClientboundExplodePacket)value, sink);
        }
    }
    @Override public void sendSystemFeedback(CommandSourceStack source, String message){
        source.m_81354_(literal(message), false);
    }
    @Override public ServerPlayer commandPlayer(CommandSourceStack source){
        try{return source.m_81375_();}
        catch(CommandSyntaxException ex){return null;}
    }
    @Override public UUID entityUuid(Entity entity){return entity.m_142081_();}
    @Override public AABB entityBox(Entity entity){return entity.m_142469_();}
    @Override public BlockPos entityBlockPos(Entity entity){return entity.m_142538_();}
    @Override public boolean isEntityRemoved(Entity entity){return entity.m_146910_();}
    @Override public Level entityLevel(Entity entity){return entity.f_19853_;}
}
