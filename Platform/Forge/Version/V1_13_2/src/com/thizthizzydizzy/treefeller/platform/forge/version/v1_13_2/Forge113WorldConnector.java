package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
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
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.state.IBlockState;
public class Forge113WorldConnector implements IWorldConnector{
    final WorldServer level;
    public Forge113WorldConnector(WorldServer level){this.level = level;}
    net.minecraft.util.math.BlockPos point(long pos){
        return new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    IBlockState state(long pos){return level.func_180495_p(point(pos));}
    private byte[] readBlockNbt(long pos){
        return Forge113Nbt.INSTANCE.writeBlockEntity(level, level.func_175625_s(point(pos)));
    }
    private void writeBlockNbt(long pos, byte[] bytes){
        net.minecraft.util.math.BlockPos p = point(pos);
        Forge113Nbt.INSTANCE.readBlockEntity(level, level.func_180495_p(p), level.func_175625_s(p), bytes);
    }
    @Override public String material(long pos){return Forge113Materials.resolveBlock(state(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new Forge113Snapshot(state(pos)), readBlockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        Forge113Snapshot blockSnap = (Forge113Snapshot)(nbt==null ? snapshot : nbt.state);
        level.func_180501_a(point(pos), blockSnap.state, 2);
        if(nbt!=null && nbt.hasNbt())writeBlockNbt(pos, nbt.at(readBlockNbt(pos)));
    }
    @Override public boolean isAir(long pos){return state(pos).func_196958_f();}
    @Override public boolean isPassable(long pos){
        net.minecraft.util.math.BlockPos p = point(pos);
        IBlockState s = level.func_180495_p(p);
        if(Forge113Materials.name(s).equals("minecraft:powder_snow"))return false;
        return s.func_196952_d(level, p).func_197766_b();
    }
    @Override public int minHeight(){return Forge113Ops.minHeight(level);}
    @Override public int maxHeight(){return Forge113Ops.maxHeight(level);}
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
        Forge113BlockDefinition target = (Forge113BlockDefinition)definition;
        IBlockState s = target.material==null ? state(pos) : Forge113Materials.block(target.material);
        if(target.persistent!=null && Forge113Ops.hasProperty(s, "persistent")){
            s = Forge113Ops.withBooleanProperty(s, "persistent", target.persistent);
        }
        level.func_180501_a(point(pos), s, 2);
        if(target.appliesNbt(Forge113Nbt.INSTANCE)){
            writeBlockNbt(pos, target.mergeBlockNbt(Forge113Nbt.INSTANCE, readBlockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        net.minecraft.util.math.BlockPos p = point(pos);
        IBlockState s = level.func_180495_p(p);
        TileEntity be = level.func_175625_s(p);
        ItemStack stack = tool==null ? ItemStack.field_190927_a : ((Forge113ItemConnector)tool).stack;
        EntityPlayerMP sp = player==null ? null : ((Forge113PlayerConnector)player).player;
        List<IItemConnector> result = new ArrayList<>();
        for(ItemStack drop : Forge113Ops.getDrops(s, level, p, be, sp, stack)){
            result.add(new Forge113ItemConnector(drop));
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack stack = ((Forge113ItemConnector)item).stack.func_77946_l();
        if(stack.func_190926_b())return;
        EntityItem entity = new EntityItem(level, BlockPos.getX(pos)+0.5, BlockPos.getY(pos)+0.5, BlockPos.getZ(pos)+0.5, stack);
        entity.func_174869_p();
        Forge113Backend.internalChanges++;
        try{level.func_72838_d(entity);}
        finally{Forge113Backend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        net.minecraft.util.math.BlockPos p = point(pos);
        IBlockState s = level.func_180495_p(p);
        EntityPlayerMP sp = ((Forge113PlayerConnector)player).player;
        Forge113Backend.internalChanges++;
        try{
            return Forge113Backend.instance.platform.fireBlockBreakEvent(level, sp, p, s);
        }finally{
            Forge113Backend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return Forge113Ops.getTimeOfDay(level) % 24000L;}
    @Override public float getMoonPhase(){return (Forge113Ops.getTimeOfDay(level) / 24000L) % 8L;}
    @Override public String getDimension(){
        String key = Forge113Ops.dimensionId(level);
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        return Identifiers.resolve(IdentifierType.BIOME, Forge113Ops.getBiome(level, point(pos)));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        Forge113BlockDefinition target = (Forge113BlockDefinition)definition;
        return target.matches(state(pos)) && (target.nbt==null || target.matchesNbt(Forge113Nbt.INSTANCE, readBlockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new Forge113Snapshot(state(pos)).axis();}
    @Override public int getLeafDistance(long pos){
        IBlockState s = state(pos);
        return Forge113Ops.getIntProperty(s, "distance", -1);
    }
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        IBlockState s = ((Forge113Snapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data)).state;
        Forge113FallingBlock handle = new Forge113FallingBlock(level, pos, feetY, s, velocity, impact, failed);
        Forge113Backend.instance.falling.put(Forge113Ops.entityUuid(handle.entity), handle);
        handle.keepAlive();
        level.func_72838_d(handle.entity);
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return Forge113Effects.prepare(level, effect);
    }
}
