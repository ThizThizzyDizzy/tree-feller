package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.block.Block;
final class Forge17Snapshot implements BlockSnapshot{
    final Block block;
    final int meta;
    Forge17Snapshot(Block block, int meta){
        this.block = block;
        this.meta = meta;
    }
    @Override public BlockAxis axis(){
        if(!Forge17Materials.isLog(block))return null;
        int bits = meta & 12;
        if(bits==4)return BlockAxis.X;
        if(bits==8)return BlockAxis.Z;
        return BlockAxis.Y;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null || !Forge17Materials.isLog(block))return this;
        int bits = axis==BlockAxis.X ? 4 : axis==BlockAxis.Z ? 8 : 0;
        return new Forge17Snapshot(block, (meta & 3) | bits);
    }
    @Override public boolean matches(BlockSnapshot other){
        if(!(other instanceof Forge17Snapshot))return false;
        Forge17Snapshot o = (Forge17Snapshot)other;
        if(Forge17Materials.isLeaves(block))return block==o.block && (meta & 7)==(o.meta & 7);
        return block==o.block && meta==o.meta;
    }
}
