package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
final class FabricSnapshotV26 implements BlockSnapshot{
    final BlockState state;
    FabricSnapshotV26(BlockState state){this.state = state;}
    @Override public BlockAxis axis(){
        if(!state.hasProperty(BlockStateProperties.AXIS))return null;
        Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
        if(axis==Direction.Axis.X)return BlockAxis.X;
        if(axis==Direction.Axis.Y)return BlockAxis.Y;
        if(axis==Direction.Axis.Z)return BlockAxis.Z;
        return null;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null||!state.hasProperty(BlockStateProperties.AXIS))return this;
        Direction.Axis target = axis==BlockAxis.X ? Direction.Axis.X : axis==BlockAxis.Z ? Direction.Axis.Z : Direction.Axis.Y;
        return new FabricSnapshotV26(state.setValue(BlockStateProperties.AXIS, target));
    }
    @Override public boolean matches(BlockSnapshot other){
        return other instanceof FabricSnapshotV26 && state.equals(((FabricSnapshotV26)other).state);
    }
}
