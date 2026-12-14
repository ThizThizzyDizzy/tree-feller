package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16;
import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import net.minecraft.class_2487;
import net.minecraft.class_2507;
public class IntermediaryNbtOpsV1_16_2 extends IntermediaryNbtOpsV1_16{
    @Override public class_2487 fromBytes(byte[] bytes){
        try{
            return class_2507.method_10627((DataInput)new DataInputStream(new ByteArrayInputStream(bytes)));
        }catch(IOException ex){
            throw new IllegalArgumentException("Invalid binary NBT", ex);
        }
    }
}
