package com.thizthizzydizzy.treefeller.platform.forge.version.v1_9_4;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.block.Block;
final class Forge194Snapshot implements BlockSnapshot{
    final Block block;
    final int meta;
    Forge194Snapshot(Block block, int meta){
        this.block = block;
        this.meta = meta;
    }
    @Override public BlockAxis axis(){
        if(!Forge194Materials.isLog(block))return null;
        int bits = meta & 12;
        if(bits==4)return BlockAxis.X;
        if(bits==8)return BlockAxis.Z;
        return BlockAxis.Y;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null || !Forge194Materials.isLog(block))return this;
        int bits = axis==BlockAxis.X ? 4 : axis==BlockAxis.Z ? 8 : 0;
        return new Forge194Snapshot(block, (meta & 3) | bits);
    }
    @Override public boolean matches(BlockSnapshot other){
        if(!(other instanceof Forge194Snapshot))return false;
        Forge194Snapshot o = (Forge194Snapshot)other;
        if(Forge194Materials.isLeaves(block))return block==o.block && (meta & 7)==(o.meta & 7);
        return block==o.block && meta==o.meta;
    }
}
