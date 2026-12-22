package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
public class SrgFlattenedWorldConnector implements IWorldConnector{
    final ServerWorld level;
    public SrgFlattenedWorldConnector(ServerWorld level){this.level = level;}
    net.minecraft.util.math.BlockPos point(long pos){
        return new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    BlockState state(long pos){return level.func_180495_p(point(pos));}
    private byte[] readBlockNbt(long pos){
        return SrgFlattenedVersions.nbt.writeBlockEntity(level, level.func_175625_s(point(pos)));
    }
    private void writeBlockNbt(long pos, byte[] bytes){
        net.minecraft.util.math.BlockPos p = point(pos);
        SrgFlattenedVersions.nbt.readBlockEntity(level, level.func_180495_p(p), level.func_175625_s(p), bytes);
    }
    @Override public String material(long pos){return SrgFlattenedMaterials.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new SrgFlattenedSnapshot(state(pos)), readBlockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        SrgFlattenedSnapshot blockSnap = (SrgFlattenedSnapshot)(nbt==null ? snapshot : nbt.state);
        level.func_180501_a(point(pos), blockSnap.state, 2);
        if(nbt!=null && nbt.hasNbt())writeBlockNbt(pos, nbt.at(readBlockNbt(pos)));
    }
    @Override public boolean isAir(long pos){return state(pos).func_196958_f();}
    @Override public boolean isPassable(long pos){
        net.minecraft.util.math.BlockPos p = point(pos);
        BlockState s = level.func_180495_p(p);
        if(SrgFlattenedMaterials.name(s).equals("minecraft:powder_snow"))return false;
        return s.func_196952_d(level, p).func_197766_b();
    }
    @Override public int minHeight(){return SrgFlattenedVersions.world.minHeight(level);}
    @Override public int maxHeight(){return SrgFlattenedVersions.world.maxHeight(level);}
    @Override public void removeBlock(long pos){
        level.func_180501_a(point(pos), Blocks.field_150350_a.func_176223_P(), 3);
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
        SrgFlattenedBlockDefinition target = (SrgFlattenedBlockDefinition)definition;
        BlockState s = target.material==null ? state(pos) : SrgFlattenedMaterials.block(target.material);
        if(target.persistent!=null && SrgFlattenedVersions.world.hasProperty(s, "persistent")){
            s = SrgFlattenedVersions.world.withBooleanProperty(s, "persistent", target.persistent);
        }
        level.func_180501_a(point(pos), s, 2);
        if(target.appliesNbt(SrgFlattenedVersions.nbt)){
            writeBlockNbt(pos, target.mergeBlockNbt(SrgFlattenedVersions.nbt, readBlockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        net.minecraft.util.math.BlockPos p = point(pos);
        BlockState s = level.func_180495_p(p);
        TileEntity be = level.func_175625_s(p);
        ItemStack stack = tool==null ? ItemStack.field_190927_a : ((SrgFlattenedItemConnector)tool).stack;
        ServerPlayerEntity sp = player==null ? null : ((SrgFlattenedPlayerConnector)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(ItemStack drop : SrgFlattenedVersions.world.getDrops(s, level, p, be, sp, stack)){
            result.add(new SrgFlattenedItemConnector(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack stack = ((SrgFlattenedItemConnector)item).stack.func_77946_l();
        if(stack.func_190926_b())return;
        ItemEntity entity = new ItemEntity(level, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.func_174869_p();
        SrgFlattenedBackend.internalChanges++;
        try{level.func_217376_c(entity);}
        finally{SrgFlattenedBackend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        net.minecraft.util.math.BlockPos p = point(pos);
        BlockState s = level.func_180495_p(p);
        ServerPlayerEntity sp = ((SrgFlattenedPlayerConnector)player).player;
        SrgFlattenedBackend.internalChanges++;
        try{
            return SrgFlattenedBackend.instance.platform.fireBlockBreakEvent(level, sp, p, s);
        }finally{
            SrgFlattenedBackend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return SrgFlattenedVersions.world.getTimeOfDay(level) % 24000L;}
    @Override public float getMoonPhase(){return (SrgFlattenedVersions.world.getTimeOfDay(level) / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = SrgFlattenedVersions.registries.dimensionId(level);
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        return Identifiers.resolve(IdentifierType.BIOME, SrgFlattenedVersions.world.getBiome(level, point(pos)));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        SrgFlattenedBlockDefinition target = (SrgFlattenedBlockDefinition)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(SrgFlattenedVersions.nbt, readBlockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new SrgFlattenedSnapshot(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        BlockState s = state(pos);
        return SrgFlattenedVersions.world.getIntProperty(s, "distance", -1);
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        BlockState s = ((SrgFlattenedSnapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        SrgFlattenedFallingBlock handle = new SrgFlattenedFallingBlock(level, pos, feetY, s, velocity, impact, failed);
        SrgFlattenedBackend.instance.falling.put(SrgFlattenedVersions.player.entityUuid(handle.entity), handle);
        handle.keepAlive();
        level.func_217376_c(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return SrgFlattenedEffects.prepare(level, effect);
    }
}
