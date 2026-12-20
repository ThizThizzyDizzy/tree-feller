package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
public class MojangPlayerOpsV1_21_11 extends MojangPlayerOpsV1_21_9{
    @Override protected String soundKeyFallback(ClientboundSoundPacket packet){
        return packet.getSound().unwrapKey().map(k -> k.identifier().toString()).orElse("");
    }
}
