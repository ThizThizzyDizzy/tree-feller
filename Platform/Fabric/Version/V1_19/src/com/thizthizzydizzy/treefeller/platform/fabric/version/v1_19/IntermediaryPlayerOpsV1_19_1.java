package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import net.minecraft.class_7439;
public class IntermediaryPlayerOpsV1_19_1 extends IntermediaryPlayerOpsV1_19{
    @Override protected boolean observeChatPacket(Object value, PacketSink sink){
        if(value instanceof class_7439){
            class_7439 packet = (class_7439)value;
            sink.message(new MessageObservation(packet.comp_906(), packet.comp_763().getString()));
            return true;
        }
        return false;
    }
}
