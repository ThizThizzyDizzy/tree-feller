package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_20_5;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangPlayerOpsV1_20_2;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
public class MojangPlayerOpsV1_20_5 extends MojangPlayerOpsV1_20_2{
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundSetActionBarTextPacket){
            sink.message(new MessageObservation(true, ((ClientboundSetActionBarTextPacket)value).text().getString()));
            return;
        }
        super.observePacket(value, sink);
    }
}
