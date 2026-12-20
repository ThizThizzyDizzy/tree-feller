package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_6.MojangPlayerOpsV1_21_6;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
public class MojangPlayerOpsV1_21_9 extends MojangPlayerOpsV1_21_6{
    @Override public boolean isOperator(MinecraftServer server, ServerPlayer player){
        return server.getPlayerList().isOp(player.nameAndId());
    }
    @Override public GameType gameMode(ServerPlayer player){return player.gameMode();}
    @Override public boolean entityOnClient(Entity entity){return entity.level().isClientSide();}
}
