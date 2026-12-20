package com.thizthizzydizzy.treefeller.platform.forge.version.v1_10_2;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
final class Forge110Nbt implements NbtAccess{
    static final Forge110Nbt INSTANCE = new Forge110Nbt();
    private Forge110Nbt(){}
    @Override public byte[] parse(String snbt){
        try{
            NBTBase tag = JsonToNBT.func_180713_a(snbt);
            if(!(tag instanceof NBTTagCompound))throw new IllegalArgumentException("Expected compound SNBT: "+snbt);
            return toBytes((NBTTagCompound)tag);
        }catch(Exception ex){
            throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);
        }
    }
    static byte[] toBytes(NBTTagCompound tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            CompressedStreamTools.func_74800_a(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(Exception ex){
            throw new IllegalStateException("Cannot serialize NBT", ex);
        }
    }
    static NBTTagCompound fromBytes(byte[] bytes){
        try{
            return CompressedStreamTools.func_74794_a(new DataInputStream(new ByteArrayInputStream(bytes)));
        }catch(Exception ex){
            throw new IllegalArgumentException("Invalid binary NBT", ex);
        }
    }
    static byte[] item(ItemStack stack){
        if(stack==null)return toBytes(new NBTTagCompound());
        return toBytes(stack.func_77955_b(new NBTTagCompound()));
    }
    static ItemStack item(byte[] bytes){
        NBTTagCompound tag = fromBytes(bytes);
        if(tag.func_82582_d())return null;
        return ItemStack.func_77949_a(tag);
    }
    static byte[] blockEntity(TileEntity tile){
        if(tile==null)return toBytes(new NBTTagCompound());
        NBTTagCompound tag = new NBTTagCompound();
        tile.func_189515_b(tag);
        return toBytes(tag);
    }
    static void blockEntity(TileEntity tile, byte[] bytes){
        if(tile==null)return;
        tile.func_145839_a(fromBytes(bytes));
    }
}
