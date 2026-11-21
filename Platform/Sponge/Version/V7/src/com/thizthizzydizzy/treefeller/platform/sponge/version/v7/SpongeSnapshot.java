package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.data.type.LogAxes;
public final class SpongeSnapshot implements BlockSnapshot{
    final BlockState state;
    SpongeSnapshot(BlockState state){this.state=state;}
    @Override public BlockAxis axis(){return state.get(Keys.LOG_AXIS).map(a -> a.equals(LogAxes.X)?BlockAxis.X:a.equals(LogAxes.Z)?BlockAxis.Z:BlockAxis.Y).orElse(null);}
    @Override public BlockSnapshot withAxis(BlockAxis axis){return new SpongeSnapshot(state.with(Keys.LOG_AXIS,axis==BlockAxis.X?LogAxes.X:axis==BlockAxis.Z?LogAxes.Z:LogAxes.Y).orElse(state));}
    @Override public boolean matches(BlockSnapshot actual){
        if(!(actual instanceof SpongeSnapshot))return false;
        BlockState current=((SpongeSnapshot)actual).state;
        BlockState expected=state;
        // Removing nearby logs starts decay without replacing the selected leaf.
        if(expected.getTrait("check_decay").isPresent())expected=expected.withTrait(expected.getTrait("check_decay").get(),false).get();
        if(current.getTrait("check_decay").isPresent())current=current.withTrait(current.getTrait("check_decay").get(),false).get();
        return expected.equals(current);
    }
}
