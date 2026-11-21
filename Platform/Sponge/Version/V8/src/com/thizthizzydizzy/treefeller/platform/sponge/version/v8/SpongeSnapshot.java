package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.util.Axis;
public final class SpongeSnapshot implements BlockSnapshot{
    final BlockState state;
    SpongeSnapshot(BlockState state){this.state=state;}
    @Override public BlockAxis axis(){return state.get(Keys.AXIS).map(a -> a.equals(Axis.X)?BlockAxis.X:a.equals(Axis.Z)?BlockAxis.Z:BlockAxis.Y).orElse(null);}
    @Override public BlockSnapshot withAxis(BlockAxis axis){return new SpongeSnapshot(state.with(Keys.AXIS,axis==BlockAxis.X?Axis.X:axis==BlockAxis.Z?Axis.Z:Axis.Y).orElse(state));}
    @Override public boolean matches(BlockSnapshot actual){
        if(!(actual instanceof SpongeSnapshot))return false;
        BlockState current=((SpongeSnapshot)actual).state;
        BlockState expected=state;
        if(current.get(Keys.DECAY_DISTANCE).isPresent())expected=expected.with(Keys.DECAY_DISTANCE,current.get(Keys.DECAY_DISTANCE).get()).orElse(expected);
        return expected.equals(current);
    }
}
