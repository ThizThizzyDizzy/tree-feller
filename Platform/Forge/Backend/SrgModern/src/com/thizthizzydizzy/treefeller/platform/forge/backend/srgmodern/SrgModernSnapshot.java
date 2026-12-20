package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
final class SrgModernSnapshot implements BlockSnapshot{
    final BlockState state;
    SrgModernSnapshot(BlockState state){this.state = state;}
    @Override public BlockAxis axis(){
        if(!state.m_61138_(BlockStateProperties.f_61365_))return null;
        Direction.Axis axis = state.m_61143_(BlockStateProperties.f_61365_);
        if(axis==Direction.Axis.X)return BlockAxis.X;
        if(axis==Direction.Axis.Y)return BlockAxis.Y;
        if(axis==Direction.Axis.Z)return BlockAxis.Z;
        return null;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null||!state.m_61138_(BlockStateProperties.f_61365_))return this;
        Direction.Axis target = axis==BlockAxis.X ? Direction.Axis.X : axis==BlockAxis.Z ? Direction.Axis.Z : Direction.Axis.Y;
        return new SrgModernSnapshot(state.m_61124_(BlockStateProperties.f_61365_, target));
    }
    @Override public boolean matches(BlockSnapshot other){
        return other instanceof SrgModernSnapshot && state.equals(((SrgModernSnapshot)other).state);
    }
}
