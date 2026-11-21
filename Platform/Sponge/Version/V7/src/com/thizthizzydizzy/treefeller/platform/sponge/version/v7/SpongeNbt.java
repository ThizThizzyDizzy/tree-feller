package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import org.spongepowered.api.block.BlockSnapshot;
import org.spongepowered.common.block.SpongeBlockSnapshot;
import net.minecraft.nbt.NBTException;
import net.minecraft.world.World;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.common.item.inventory.util.ItemStackUtil;
final class SpongeNbt implements NbtAccess{
    static final SpongeNbt INSTANCE=new SpongeNbt();
    @Override public byte[] parse(String snbt){try{return bytes(JsonToNBT.func_180713_a(snbt));}catch(NBTException ex){throw new IllegalArgumentException("Invalid SNBT",ex);}}
    static byte[] bytes(NBTTagCompound tag){try{ByteArrayOutputStream output=new ByteArrayOutputStream();CompressedStreamTools.func_74800_a(tag,new DataOutputStream(output));return output.toByteArray();}catch(IOException ex){throw new IllegalStateException(ex);}}
    static NBTTagCompound tag(byte[] bytes){try{return CompressedStreamTools.func_74794_a(new DataInputStream(new ByteArrayInputStream(bytes)));}catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT",ex);}}
    static ItemStack withMaterial(ItemStack original,ItemStack target){
        NBTTagCompound data=tag(item(original));
        data.func_74778_a("id",target.getType().getId());
        net.minecraft.item.ItemStack nativeTarget=ItemStackUtil.toNative(target);
        if(nativeTarget.func_77981_g())data.func_74777_a("Damage",(short)nativeTarget.func_77960_j());
        return item(bytes(data));
    }
    static byte[] item(ItemStack item){return bytes(ItemStackUtil.toNative(item).func_77955_b(new NBTTagCompound()));}
    static ItemStack item(byte[] data){return ItemStackUtil.fromNative(new net.minecraft.item.ItemStack(tag(data)));}
    static boolean hiddenFlag(ItemStack item,int mask){return (tag(item(item)).func_74775_l("tag").func_74762_e("HideFlags")&mask)!=0;}
    private static TileEntity tile(SpongeWorldConnector world,long pos){
        BlockPos point=new BlockPos(com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getX(pos),com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getY(pos),com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getZ(pos));
        // Sponge hides the broken tile in its transaction view while Core reads the restored block.
        return ((World)world.world).func_175726_f(point).func_177434_r().get(point);
    }
    static void restore(SpongeWorldConnector world,long pos,BlockSnapshot snapshot){
        int x=com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getX(pos),y=com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getY(pos),z=com.thizthizzydizzy.treefeller.core.connector.world.BlockPos.getZ(pos);
        SpongeNativeBlocks.set(world.world,x,y,z,snapshot.getState());
        ((SpongeBlockSnapshot)snapshot).getCompound().ifPresent(data -> {
            World nativeWorld=(World)world.world;
            TileEntity tile=TileEntity.func_190200_a(nativeWorld,data);
            if(tile==null)throw new IllegalStateException("Cannot restore block entity snapshot at "+x+","+y+","+z);
            nativeWorld.func_175690_a(new BlockPos(x,y,z),tile);
        });
    }
    static byte[] block(SpongeWorldConnector world,long pos){TileEntity tile=tile(world,pos);return bytes(tile==null?new NBTTagCompound():tile.func_189515_b(new NBTTagCompound()));}
    static void block(SpongeWorldConnector world,long pos,byte[] data){TileEntity tile=tile(world,pos);if(tile!=null){tile.func_145839_a(tag(data));tile.func_70296_d();}}
}
