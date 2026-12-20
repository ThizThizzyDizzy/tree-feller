package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened.SrgFlattenedNbtOpsV1_16;
import net.minecraft.block.BlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedNbtOpsV1_15 extends SrgFlattenedNbtOpsV1_16{
    @Override public void readBlockEntity(ServerWorld level, BlockState state, TileEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.func_145839_a(fromBytes(bytes));
        entity.func_70296_d();
    }
    @Override protected String parseText(String raw){
        try{
            ITextComponent c = ITextComponent.Serializer.func_150699_a(raw);
            return c==null ? raw : c.getString();
        }catch(Exception ex){
            return raw;
        }
    }
}
