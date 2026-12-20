package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.block.BlockState;
import net.minecraft.util.Direction;
final class SrgFlattenedSnapshot implements BlockSnapshot{
    final BlockState state;
    SrgFlattenedSnapshot(BlockState state){this.state = state;}
    @Override public BlockAxis axis(){
        Direction.Axis axis = SrgFlattenedVersions.world.getAxis(state);
        if(axis==Direction.Axis.X)return BlockAxis.X;
        if(axis==Direction.Axis.Y)return BlockAxis.Y;
        if(axis==Direction.Axis.Z)return BlockAxis.Z;
        return null;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null)return this;
        Direction.Axis target = axis==BlockAxis.X ? Direction.Axis.X : axis==BlockAxis.Z ? Direction.Axis.Z : Direction.Axis.Y;
        return new SrgFlattenedSnapshot(SrgFlattenedVersions.world.withAxis(state, target));
    }
    @Override public boolean matches(BlockSnapshot other){
        return other instanceof SrgFlattenedSnapshot && state.equals(((SrgFlattenedSnapshot)other).state);
    }
}
