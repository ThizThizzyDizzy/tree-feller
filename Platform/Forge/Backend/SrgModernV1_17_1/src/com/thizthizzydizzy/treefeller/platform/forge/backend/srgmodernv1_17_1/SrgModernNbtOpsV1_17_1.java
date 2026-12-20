package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_17_1;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernNbtOpsV1_20_2;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
public class SrgModernNbtOpsV1_17_1 extends SrgModernNbtOpsV1_20_2{
    @Override protected Component literal(String text){return new TextComponent(text);}
    @Override public byte[] writeBlockEntity(ServerLevel level, BlockEntity entity){
        if(entity==null)return toBytes(new CompoundTag());
        CompoundTag out = new CompoundTag();
        entity.m_6945_(out);
        return toBytes(out);
    }
}
