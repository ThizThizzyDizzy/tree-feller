package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
public class MojangWorldOpsV1_21_5 extends MojangWorldOpsV1_21_2{
    @Override public void playSound(ServerLevel level, double x, double y, double z, SoundEvent sound, float volume, float pitch){
        level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, volume, pitch);
    }
    @Override public void setBlockNoPhysics(ServerLevel level, BlockPos pos, BlockState state){
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
    }
}
