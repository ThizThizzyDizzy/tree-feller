package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
final class Forge113Snapshot implements BlockSnapshot{
    final IBlockState state;
    Forge113Snapshot(IBlockState state){this.state = state;}
    @Override public BlockAxis axis(){
        EnumFacing.Axis axis = Forge113Ops.getAxis(state);
        if(axis==EnumFacing.Axis.X)return BlockAxis.X;
        if(axis==EnumFacing.Axis.Y)return BlockAxis.Y;
        if(axis==EnumFacing.Axis.Z)return BlockAxis.Z;
        return null;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null)return this;
        EnumFacing.Axis target = axis==BlockAxis.X ? EnumFacing.Axis.X : axis==BlockAxis.Z ? EnumFacing.Axis.Z : EnumFacing.Axis.Y;
        return new Forge113Snapshot(Forge113Ops.withAxis(state, target));
    }
    @Override public boolean matches(BlockSnapshot other){
        return other instanceof Forge113Snapshot && state.equals(((Forge113Snapshot)other).state);
    }
}
