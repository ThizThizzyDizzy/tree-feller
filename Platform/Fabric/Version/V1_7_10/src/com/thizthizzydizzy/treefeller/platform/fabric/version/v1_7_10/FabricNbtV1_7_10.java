package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.class_1071;
import net.minecraft.class_1949;
import net.minecraft.class_226;
import net.minecraft.class_322;
import net.minecraft.class_528;
import net.minecraft.class_605;
final class FabricNbtV1_7_10 implements NbtAccess{
    static final FabricNbtV1_7_10 INSTANCE = new FabricNbtV1_7_10();
    private FabricNbtV1_7_10(){}
    @Override public byte[] parse(String snbt){
        try{
            class_605 tag = class_1949.method_7377(snbt);
            if(!(tag instanceof class_322))throw new IllegalArgumentException("Expected compound SNBT: "+snbt);
            return toBytes((class_322)tag);
        }catch(Exception ex){
            throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);
        }
    }
    static byte[] toBytes(class_322 tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            class_528.method_7359(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(Exception ex){
            throw new IllegalStateException("Cannot serialize NBT", ex);
        }
    }
    static class_322 fromBytes(byte[] bytes){
        try{
            return class_528.method_7363(new DataInputStream(new ByteArrayInputStream(bytes)));
        }catch(Exception ex){
            throw new IllegalArgumentException("Invalid binary NBT", ex);
        }
    }
    static byte[] item(class_1071 stack){
        if(stack==null)return toBytes(new class_322());
        return toBytes(stack.method_3424(new class_322()));
    }
    static class_1071 item(byte[] bytes){
        class_322 tag = fromBytes(bytes);
        if(tag.method_4386())return null;
        return class_1071.method_3408(tag);
    }
    static byte[] blockEntity(class_226 tile){
        if(tile==null)return toBytes(new class_322());
        class_322 tag = new class_322();
        tile.method_541(tag);
        return toBytes(tag);
    }
    static void blockEntity(class_226 tile, byte[] bytes){
        if(tile==null)return;
        tile.method_537(fromBytes(bytes));
    }
}
