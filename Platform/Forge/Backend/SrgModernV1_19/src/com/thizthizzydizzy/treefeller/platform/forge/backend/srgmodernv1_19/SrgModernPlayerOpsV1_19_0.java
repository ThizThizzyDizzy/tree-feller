package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import java.lang.reflect.Field;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
public class SrgModernPlayerOpsV1_19_0 extends SrgModernPlayerOpsV1_19{
    // In 1.19 the system chat packet carries a chat type ID instead of an overlay flag.
    private static final Field TYPE_ID = field(ClientboundSystemChatPacket.class, "f_237850_");
    private static final int GAME_INFO = 2;
    @Override public void sendMessage(ServerPlayer player, String message, boolean actionBar){
        player.m_5661_(literal(message), actionBar);
    }
    @Override public void sendSystemFeedback(CommandSourceStack source, String message){
        source.m_81354_(literal(message), false);
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundSystemChatPacket){
            ClientboundSystemChatPacket packet = (ClientboundSystemChatPacket)value;
            try{
                sink.message(new MessageObservation(TYPE_ID.getInt(packet)==GAME_INFO, packet.f_237849_().getString()));
            }catch(IllegalAccessException ex){
                throw new IllegalStateException(ex);
            }
            return;
        }
        super.observePacket(value, sink);
    }
}
