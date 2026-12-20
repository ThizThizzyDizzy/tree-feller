package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19_3;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernPlayerOpsV1_20_2;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.block.state.BlockState;
public class SrgModernPlayerOpsV1_19_4 extends SrgModernPlayerOpsV1_20_2{
    private static final Field CONN_1_19 = field(ServerGamePacketListenerImpl.class, "f_9742_");
    @Override protected Connection connection(ServerPlayer player) throws IllegalAccessException{
        return (Connection)CONN_1_19.get(player.f_8906_);
    }
    @Override public ServerLevel playerWorld(ServerPlayer player){
        return (ServerLevel)entityLevel(player);
    }
    @Override public void sendBlockChange(ServerPlayer player, BlockPos pos, BlockState state){
        player.f_8906_.m_9829_(new ClientboundBlockUpdatePacket(pos, state));
    }
}
