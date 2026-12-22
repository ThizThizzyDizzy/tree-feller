package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
public class SrgModernWorldConnector implements IWorldConnector{
    final ServerLevel level;
    public SrgModernWorldConnector(ServerLevel level){this.level = level;}
    net.minecraft.core.BlockPos point(long pos){
        return new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    BlockState state(long pos){return level.m_8055_(point(pos));}
    private byte[] readBlockNbt(long pos){
        return SrgModernVersions.nbt.writeBlockEntity(level, level.m_7702_(point(pos)));
    }
    private void writeBlockNbt(long pos, byte[] bytes){
        net.minecraft.core.BlockPos p = point(pos);
        SrgModernVersions.nbt.readBlockEntity(level, level.m_8055_(p), level.m_7702_(p), bytes);
    }
    @Override public String material(long pos){return SrgModernMaterials.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new SrgModernSnapshot(state(pos)), readBlockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        SrgModernSnapshot blockSnap = (SrgModernSnapshot)(nbt==null ? snapshot : nbt.state);
        level.m_7731_(point(pos), blockSnap.state, 2);
        if(nbt!=null && nbt.hasNbt())writeBlockNbt(pos, nbt.at(readBlockNbt(pos)));
    }
    @Override public boolean isAir(long pos){return state(pos).m_60795_();}
    @Override public boolean isPassable(long pos){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.m_8055_(p);
        if(SrgModernMaterials.name(s).equals("minecraft:powder_snow"))return false;
        return s.m_60812_(level, p).m_83281_();
    }
    @Override public int minHeight(){return SrgModernVersions.world.minHeight(level);}
    @Override public int maxHeight(){return SrgModernVersions.world.maxHeight(level);}
    @Override public void removeBlock(long pos){
        level.m_7731_(point(pos), Blocks.f_50016_.m_49966_(), 3);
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
        SrgModernBlockDefinition target = (SrgModernBlockDefinition)definition;
        BlockState s = target.material==null ? state(pos) : SrgModernMaterials.block(target.material);
        if(target.persistent!=null && s.m_61138_(BlockStateProperties.f_61447_)){
            s = s.m_61124_(BlockStateProperties.f_61447_, target.persistent);
        }
        level.m_7731_(point(pos), s, 2);
        if(target.appliesNbt(SrgModernVersions.nbt)){
            writeBlockNbt(pos, target.mergeBlockNbt(SrgModernVersions.nbt, readBlockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.m_8055_(p);
        BlockEntity be = level.m_7702_(p);
        ItemStack stack = tool==null ? ItemStack.f_41583_ : ((SrgModernItemConnector)tool).stack;
        ServerPlayer sp = player==null ? null : ((SrgModernPlayerConnector)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(ItemStack drop : SrgModernVersions.world.getDrops(s, level, p, be, sp, stack)){
            result.add(new SrgModernItemConnector(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack stack = ((SrgModernItemConnector)item).stack.m_41777_();
        if(stack.m_41619_())return;
        ItemEntity entity = new ItemEntity(level, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.m_32060_();
        SrgModernBackend.internalChanges++;
        try{level.m_7967_(entity);}
        finally{SrgModernBackend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        net.minecraft.core.BlockPos p = point(pos);
        BlockState s = level.m_8055_(p);
        ServerPlayer sp = ((SrgModernPlayerConnector)player).player;
        SrgModernBackend.internalChanges++;
        try{
            return SrgModernBackend.instance.platform.fireBlockBreakEvent(level, sp, p, s);
        }finally{
            SrgModernBackend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return SrgModernVersions.world.getTimeOfDay(level) % 24000L;}
    @Override public float getMoonPhase(){return (SrgModernVersions.world.getTimeOfDay(level) / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = SrgModernVersions.registries.dimensionId(level);
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        return Identifiers.resolve(IdentifierType.BIOME, SrgModernVersions.world.getBiome(level, point(pos)));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        SrgModernBlockDefinition target = (SrgModernBlockDefinition)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(SrgModernVersions.nbt, readBlockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new SrgModernSnapshot(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        BlockState s = state(pos);
        return s.m_61138_(BlockStateProperties.f_61414_) ? s.m_61143_(BlockStateProperties.f_61414_) : -1;
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        BlockState s = ((SrgModernSnapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        SrgModernFallingBlock handle = new SrgModernFallingBlock(level, pos, feetY, s, velocity, impact, failed);
        SrgModernBackend.instance.falling.put(SrgModernVersions.player.entityUuid(handle.entity), handle);
        handle.keepAlive();
        level.m_7967_(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return SrgModernEffects.prepare(level, effect);
    }
}
