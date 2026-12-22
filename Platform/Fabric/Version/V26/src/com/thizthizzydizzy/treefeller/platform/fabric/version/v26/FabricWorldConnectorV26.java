package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public class FabricWorldConnectorV26 implements IWorldConnector{
    final ServerLevel level;
    public FabricWorldConnectorV26(ServerLevel level){this.level = level;}
    net.minecraft.core.BlockPos point(long pos){
        return new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    BlockState state(long pos){return level.getBlockState(point(pos));}
    @Override public String material(long pos){return FabricMaterialsV26.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new FabricSnapshotV26(state(pos)), FabricNbtV26.block(level, pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        FabricSnapshotV26 blockSnap = (FabricSnapshotV26)(nbt==null ? snapshot : nbt.state);
        level.setBlock(point(pos), blockSnap.state, Block.UPDATE_CLIENTS);
        if(nbt!=null && nbt.hasNbt())FabricNbtV26.block(level, pos, nbt.at(FabricNbtV26.block(level, pos)));
    }
    @Override public boolean isAir(long pos){return state(pos).isAir();}
    @Override public boolean isPassable(long pos){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        if(FabricMaterialsV26.name(s).equals("minecraft:powder_snow"))return false;
        return s.getCollisionShape(level, p).isEmpty();
    }
    @Override public int minHeight(){return level.getMinY();}
    @Override public int maxHeight(){return level.getMaxY();}
    @Override public void removeBlock(long pos){
        level.setBlock(point(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }
    @Override public boolean isUnchanged(long pos, BlockSnapshot expected){
        return expected.matches(snapshot(pos));
    }
    @Override public boolean removeBlock(long pos, BlockSnapshot expected){
        if(!isUnchanged(pos, expected))return false;
        removeBlock(pos);
        return true;
    }
    @Override public void setBlock(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV26 target = (FabricBlockDefinitionV26)definition;
        BlockState s = target.material==null ? state(pos) : FabricMaterialsV26.block(target.material);
        if(target.persistent!=null && s.hasProperty(BlockStateProperties.PERSISTENT)){
            s = s.setValue(BlockStateProperties.PERSISTENT, target.persistent);
        }
        level.setBlock(point(pos), s, Block.UPDATE_CLIENTS);
        if(target.appliesNbt(FabricNbtV26.INSTANCE)){
            FabricNbtV26.block(level, pos, target.mergeBlockNbt(FabricNbtV26.INSTANCE, FabricNbtV26.block(level, pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        BlockEntity be = level.getBlockEntity(p);
        ItemStack stack = tool==null ? ItemStack.EMPTY : ((FabricItemConnectorV26)tool).stack;
        if(s.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(s))return Collections.emptyList();
        ServerPlayer sp = player==null ? null : ((FabricPlayerConnectorV26)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(ItemStack drop : Block.getDrops(s, level, p, be, sp, (ItemInstance)(Object)stack)){
            result.add(new FabricItemConnectorV26(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack stack = ((FabricItemConnectorV26)item).stack.copy();
        if(stack.isEmpty())return;
        ItemEntity entity = new ItemEntity(level, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.setDefaultPickUpDelay();
        FabricBackendV26.internalChanges++;
        try{level.addFreshEntity(entity);}
        finally{FabricBackendV26.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        BlockEntity be = level.getBlockEntity(p);
        ServerPlayer sp = ((FabricPlayerConnectorV26)player).player;
        FabricBackendV26.internalChanges++;
        try{
            return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, sp, p, s, be);
        }finally{
            FabricBackendV26.internalChanges--;
        }
    }
    @Override public float getDayTime(){return level.getDefaultClockTime() % 24000L;}
    @Override public float getMoonPhase(){return (level.getDefaultClockTime() / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = level.dimension().identifier().toString();
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        String key = level.getBiome(point(pos)).unwrapKey().map(k -> k.identifier().toString()).orElse("minecraft:plains");
        return Identifiers.resolve(IdentifierType.BIOME, key);
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV26 target = (FabricBlockDefinitionV26)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(FabricNbtV26.INSTANCE, FabricNbtV26.block(level, pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new FabricSnapshotV26(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        BlockState s = state(pos);
        return s.hasProperty(BlockStateProperties.DISTANCE) ? s.getValue(BlockStateProperties.DISTANCE) : -1;
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        BlockState s = ((FabricSnapshotV26)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        FabricFallingBlockV26 handle = new FabricFallingBlockV26(level, pos, feetY, s, velocity, impact, failed);
        FabricBackendV26.instance.falling.put(handle.entity.getUUID(), handle);
        handle.keepAlive();
        level.addFreshEntity(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return FabricEffectsV26.prepare(level, effect);
    }
}
