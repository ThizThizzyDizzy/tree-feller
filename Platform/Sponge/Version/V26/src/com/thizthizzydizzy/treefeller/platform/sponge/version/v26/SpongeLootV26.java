package com.thizthizzydizzy.treefeller.platform.sponge.version.v26;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.world.server.ServerWorld;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.ArrayList;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeLoot;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeItemConnector;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.api.item.inventory.ItemStack;
/** API 8 / Minecraft 1.16.5 native loot context. */
public final class SpongeLootV26 implements SpongeLoot{
    @Override public List<IItemConnector> drops(ServerWorld world,long position,ItemStack tool,ServerPlayer player){
        ServerLevel level=(ServerLevel)world;
        net.minecraft.core.BlockPos pos=new net.minecraft.core.BlockPos(BlockPos.getX(position),BlockPos.getY(position),BlockPos.getZ(position));
        List<IItemConnector> result=new ArrayList<>();
        for(net.minecraft.world.item.ItemStack item:Block.getDrops((BlockState)world.block(pos.getX(),pos.getY(),pos.getZ()),level,pos,level.getChunkAt(pos).getBlockEntities().get(pos),(Entity)player,(ItemInstance)(Object)tool))result.add(new SpongeItemConnector((ItemStack)(Object)item));
        return result;
    }
}
