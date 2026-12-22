package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public class MojangWorldConnector implements IWorldConnector{
    final ServerLevel level;
    public MojangWorldConnector(ServerLevel level){this.level = level;}
    net.minecraft.core.BlockPos point(long pos){
        return new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    BlockState state(long pos){return level.getBlockState(point(pos));}
    private byte[] readBlockNbt(long pos){
        return MojangVersions.nbt.writeBlockEntity(level, level.getBlockEntity(point(pos)));
    }
    private void writeBlockNbt(long pos, byte[] bytes){
        net.minecraft.core.BlockPos p = point(pos);
        MojangVersions.nbt.readBlockEntity(level, level.getBlockState(p), level.getBlockEntity(p), bytes);
    }
    @Override public String material(long pos){return MojangMaterials.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new MojangSnapshot(state(pos)), readBlockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        MojangSnapshot blockSnap = (MojangSnapshot)(nbt==null ? snapshot : nbt.state);
        level.setBlock(point(pos), blockSnap.state, Block.UPDATE_CLIENTS);
        if(nbt!=null && nbt.hasNbt())writeBlockNbt(pos, nbt.at(readBlockNbt(pos)));
    }
    @Override public boolean isAir(long pos){return state(pos).isAir();}
    @Override public boolean isPassable(long pos){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        if(MojangMaterials.name(s).equals("minecraft:powder_snow"))return false;
        return s.getCollisionShape(level, p).isEmpty();
    }
    @Override public int minHeight(){return MojangVersions.world.minHeight(level);}
    @Override public int maxHeight(){return MojangVersions.world.maxHeight(level);}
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
        MojangBlockDefinition target = (MojangBlockDefinition)definition;
        BlockState s = target.material==null ? state(pos) : MojangMaterials.block(target.material);
        if(target.persistent!=null && s.hasProperty(BlockStateProperties.PERSISTENT)){
            s = s.setValue(BlockStateProperties.PERSISTENT, target.persistent);
        }
        level.setBlock(point(pos), s, Block.UPDATE_CLIENTS);
        if(target.appliesNbt(MojangVersions.nbt)){
            writeBlockNbt(pos, target.mergeBlockNbt(MojangVersions.nbt, readBlockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        ItemStack stack = tool==null ? ItemStack.EMPTY : ((MojangItemConnector)tool).stack;
        if(s.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(s))return Collections.emptyList();
        BlockEntity be = level.getBlockEntity(p);
        ServerPlayer sp = player==null ? null : ((MojangPlayerConnector)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(ItemStack drop : MojangVersions.world.getDrops(s, level, p, be, sp, stack)){
            result.add(new MojangItemConnector(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack stack = ((MojangItemConnector)item).stack.copy();
        if(stack.isEmpty())return;
        ItemEntity entity = new ItemEntity(level, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.setDefaultPickUpDelay();
        MojangBackend.internalChanges++;
        try{level.addFreshEntity(entity);}
        finally{MojangBackend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.getBlockState(p);
        ServerPlayer sp = ((MojangPlayerConnector)player).player;
        MojangBackend.internalChanges++;
        try{
            return MojangBackend.instance.platform.fireBlockBreakEvent(level, sp, p, s);
        }finally{
            MojangBackend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return MojangVersions.world.getTimeOfDay(level) % 24000L;}
    @Override public float getMoonPhase(){return (MojangVersions.world.getTimeOfDay(level) / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = MojangVersions.registries.dimensionId(level);
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        return Identifiers.resolve(IdentifierType.BIOME, MojangVersions.world.getBiome(level, point(pos)));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        MojangBlockDefinition target = (MojangBlockDefinition)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(MojangVersions.nbt, readBlockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new MojangSnapshot(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        BlockState s = state(pos);
        return s.hasProperty(BlockStateProperties.DISTANCE) ? s.getValue(BlockStateProperties.DISTANCE) : -1;
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        BlockState s = ((MojangSnapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        MojangFallingBlock handle = new MojangFallingBlock(level, pos, feetY, s, velocity, impact, failed);
        MojangBackend.instance.falling.put(handle.entity.getUUID(), handle);
        handle.keepAlive();
        level.addFreshEntity(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return MojangEffects.prepare(level, effect);
    }
}
