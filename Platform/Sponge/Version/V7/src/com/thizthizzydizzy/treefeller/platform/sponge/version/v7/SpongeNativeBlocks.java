package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.world.BlockChangeFlags;
import org.spongepowered.api.world.World;
import org.spongepowered.common.bridge.world.chunk.ChunkBridge;
/** Programmatic placements do not dispatch additional player break transactions. */
final class SpongeNativeBlocks{
    static boolean passable(World target,int x,int y,int z){
        net.minecraft.world.World world=(net.minecraft.world.World)target;BlockPos pos=new BlockPos(x,y,z);
        IBlockState state=world.func_180495_p(pos);
        return state.func_177230_c().func_176205_b(world,pos);
    }
    static void set(World target,int x,int y,int z,BlockState state){
        net.minecraft.world.World world=(net.minecraft.world.World)target;
        BlockPos pos=new BlockPos(x,y,z);
        IBlockState previous=world.func_180495_p(pos),next=(IBlockState)state;
        if(previous.equals(next))return;
        TreeFellerSponge.instance.recordInternal(target,x,y,z);
        ((ChunkBridge)world.func_175726_f(pos)).bridge$setBlockState(pos,next,previous,BlockChangeFlags.NONE);
        world.func_175664_x(pos);
        world.func_184138_a(pos,previous,next,2);
    }
}
