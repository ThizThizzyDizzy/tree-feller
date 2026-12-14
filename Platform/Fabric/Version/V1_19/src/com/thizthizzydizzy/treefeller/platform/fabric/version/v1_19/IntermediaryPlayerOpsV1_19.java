package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17.IntermediaryPlayerOpsV1_17;
import java.lang.reflect.Method;
import net.minecraft.class_2561;
import net.minecraft.class_7439;
public class IntermediaryPlayerOpsV1_19 extends IntermediaryPlayerOpsV1_17{
    private static final Method MESSAGE_TYPE_ID = findMethod(class_7439.class, "comp_807");
    private static Method findMethod(Class<?> owner, String name){
        try{return owner.getMethod(name);}
        catch(NoSuchMethodException ex){return null;}
    }
    @Override public class_2561 literal(String text){return class_2561.method_43470(text);}
    @Override public String textString(class_2561 text){return text==null ? "" : text.getString();}
    @Override protected boolean observeChatPacket(Object value, PacketSink sink){
        if(value instanceof class_7439){
            class_7439 packet = (class_7439)value;
            boolean overlay = false;
            if(MESSAGE_TYPE_ID!=null){
                try{overlay = ((Integer)MESSAGE_TYPE_ID.invoke(packet))==2;}
                catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
            }
            sink.message(new MessageObservation(overlay, packet.comp_763().getString()));
            return true;
        }
        return false;
    }
}
