package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_6;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2.MojangNbtOpsV1_21_5;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
public class MojangNbtOpsV1_21_6 extends MojangNbtOpsV1_21_5{
    @Override public void readBlockEntity(ServerLevel level, BlockState state, BlockEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), fromBytes(bytes)));
        entity.setChanged();
    }
}
