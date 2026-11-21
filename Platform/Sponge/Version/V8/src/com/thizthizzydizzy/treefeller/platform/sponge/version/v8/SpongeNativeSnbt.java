package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.TagParser;
/** Native fallback for Sponge API 9, which does not expose the SNBT data format. */
final class SpongeNativeSnbt{
    static byte[] parse(String text){
        try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();NbtIo.write(TagParser.parseTag(text),new DataOutputStream(bytes));return bytes.toByteArray();}
        catch(IOException|CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT",ex);}
    }
}
