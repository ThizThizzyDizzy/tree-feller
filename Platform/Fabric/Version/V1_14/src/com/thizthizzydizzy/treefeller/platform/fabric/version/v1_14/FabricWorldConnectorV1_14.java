package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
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
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
public class FabricWorldConnectorV1_14 implements IWorldConnector{
    final class_3218 world;
    public FabricWorldConnectorV1_14(class_3218 world){this.world = world;}
    class_2338 point(long pos){return new class_2338(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));}
    class_2680 state(long pos){return world.method_8320(point(pos));}
    private byte[] blockNbt(long pos){
        class_2586 be = world.method_8321(point(pos));
        return IntermediaryVersions.nbt.writeBlockEntity(world, be);
    }
    private void applyBlockNbt(long pos, byte[] bytes){
        class_2338 p = point(pos);
        class_2586 be = world.method_8321(p);
        if(be!=null)IntermediaryVersions.nbt.readBlockEntity(world, world.method_8320(p), be, bytes);
    }
    @Override public String material(long pos){return FabricMaterialsV1_14.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new FabricSnapshotV1_14(state(pos)), blockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        FabricSnapshotV1_14 blockSnap = (FabricSnapshotV1_14)(nbt==null ? snapshot : nbt.state);
        world.method_8652(point(pos), blockSnap.state, 2);
        if(nbt!=null && nbt.hasNbt())applyBlockNbt(pos, nbt.at(blockNbt(pos)));
    }
    @Override public boolean isAir(long pos){return IntermediaryVersions.world.isAir(state(pos));}
    @Override public boolean isPassable(long pos){
        class_2338 p = point(pos);
        return IntermediaryVersions.world.isPassable(world, p, world.method_8320(p));
    }
    @Override public int minHeight(){return IntermediaryVersions.world.minHeight(world);}
    @Override public int maxHeight(){return IntermediaryVersions.world.maxHeight(world);}
    @Override public void removeBlock(long pos){
        world.method_8652(point(pos), FabricMaterialsV1_14.block("minecraft:air"), 3);
    }
    @Override public boolean isUnchanged(long pos, BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos, BlockSnapshot expected){
        if(!isUnchanged(pos, expected))return false;
        removeBlock(pos);
        return true;
    }
    @Override public void setBlock(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV1_14 target = (FabricBlockDefinitionV1_14)definition;
        class_2680 s = target.material==null ? state(pos) : FabricMaterialsV1_14.block(target.material);
        if(target.persistent!=null){
            s = FabricSnapshotV1_14.setPersistent(s, target.persistent);
        }
        world.method_8652(point(pos), s, 2);
        if(target.appliesNbt(IntermediaryVersions.nbt)){
            applyBlockNbt(pos, target.mergeBlockNbt(IntermediaryVersions.nbt, blockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        class_2338 p = point(pos);
        class_2680 s = world.method_8320(p);
        class_1799 stack = tool==null ? class_1799.field_8037 : ((FabricItemConnectorV1_14)tool).stack;
        if(!IntermediaryVersions.world.canHarvest(s, stack))return Collections.emptyList();
        class_2586 be = world.method_8321(p);
        class_3222 sp = player==null ? null : ((FabricPlayerConnectorV1_14)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(class_1799 drop : class_2248.method_9609(s, world, p, be, sp, stack)){
            result.add(new FabricItemConnectorV1_14(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        class_1799 stack = ((FabricItemConnectorV1_14)item).stack.method_7972();
        if(stack.method_7960())return;
        class_1542 entity = new class_1542(world, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.method_6988();
        FabricBackendV1_14.internalChanges++;
        try{world.method_8649(entity);}
        finally{FabricBackendV1_14.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        class_2338 p = point(pos);
        class_2680 s = world.method_8320(p);
        class_2586 be = world.method_8321(p);
        class_3222 sp = ((FabricPlayerConnectorV1_14)player).player;
        FabricBackendV1_14.internalChanges++;
        try{
            return IntermediaryVersions.hooks.fireBlockBreakEvent(world, sp, p, s, be);
        }finally{
            FabricBackendV1_14.internalChanges--;
        }
    }
    @Override public float getDayTime(){return IntermediaryVersions.world.getTimeOfDay(world) % 24000L;}
    @Override public float getMoonPhase(){return (IntermediaryVersions.world.getTimeOfDay(world) / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = IntermediaryVersions.registries.dimensionId(world);
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        return Identifiers.resolve(IdentifierType.BIOME, IntermediaryVersions.world.getBiome(world, point(pos)));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV1_14 target = (FabricBlockDefinitionV1_14)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(IntermediaryVersions.nbt, blockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new FabricSnapshotV1_14(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        return FabricSnapshotV1_14.getLeafDistance(state(pos));
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        class_2680 s = ((FabricSnapshotV1_14)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        FabricFallingBlockV1_14 handle = new FabricFallingBlockV1_14(world, pos, feetY, s, velocity, impact, failed);
        FabricBackendV1_14.instance.falling.put(handle.entity.method_5667(), handle);
        handle.keepAlive();
        world.method_8649(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return FabricEffectsV1_14.prepare(world, effect);
    }
}
