package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.*;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.definition.BukkitBlockDefinition;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Leaves;
/** Native region calls and immutable chunk read views; Core owns the coordination lifecycle. */
public final class FoliaWorldConnector extends BukkitWorldConnector{
    private final TreeFellerBukkit plugin;
    public FoliaWorldConnector(TreeFellerBukkit plugin,World world){super(world);this.plugin=plugin;}
    private Location location(long pos){return new Location(getWorld(),BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));}
    private boolean owns(long pos){return plugin.scheduling.owns(location(pos));}
    @Override public boolean canAccess(long pos){return RegionWork.current()!=null||owns(pos)&&getWorld().isChunkLoaded(BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4);}
    @Override public boolean requiresCoordination(){return true;}
    @Override public <T> T call(long pos,Supplier<T> action){
        if(owns(pos)&&getWorld().isChunkLoaded(BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4))return action.get();
        RegionWork.Job owner=RegionWork.current();
        CompletableFuture<T> done=new CompletableFuture<>();
        getWorld().getChunkAtAsync(BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4,true).whenComplete((chunk,error) -> {
            if(error!=null){done.completeExceptionally(error);return;}
            Runnable invoke=() -> {try{if(owner!=null&&!owner.valid())throw new IllegalStateException("Felling coordinator closed");done.complete(action.get());}catch(Throwable ex){done.completeExceptionally(ex);}};
            if(owns(pos))invoke.run();else plugin.scheduling.locationNow(location(pos),invoke);
        });
        return RegionWork.await(done);
    }
    @Override public void execute(long pos,Runnable action){
        if(owns(pos))action.run();else getWorld().getChunkAtAsync(BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4,true).thenRun(() -> plugin.scheduling.locationNow(location(pos),action));
    }
    @Override public void coordinate(IPlayerConnector player,Runnable action){RegionWork.coordinate(player,this,action);}
    @Override public void schedule(long pos,int delay,Runnable action){
        Runnable scheduled=RegionWork.wrap(action);
        if(owns(pos))super.schedule(pos,delay,scheduled);
        else getWorld().getChunkAtAsync(BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4,true).thenRun(() -> super.schedule(pos,delay,scheduled));
    }
    private <T> T scalar(String key,Supplier<T> action){RegionWork.Job job=RegionWork.current();return job==null?action.get():job.memo(this,key,action);}
    private long anchor(){RegionWork.Job job=RegionWork.current();return job==null?0:job.origin;}
    @Override public float getDayTime(){if(RegionWork.current()==null)return super.getDayTime();return scalar("day-time",() -> call(anchor(),() -> super.getDayTime()));}
    @Override public float getMoonPhase(){if(RegionWork.current()==null)return super.getMoonPhase();return scalar("moon-phase",() -> call(anchor(),() -> super.getMoonPhase()));}
    private FoliaOriginalBreak original(long pos){
        RegionWork.Job job=RegionWork.current();
        if(job==null||job.sourceHandled||job.world!=this||job.origin!=pos||!(job.original instanceof FoliaOriginalBreak))return null;
        return (FoliaOriginalBreak)job.original;
    }
    private FoliaChunkCapture capture(long pos){
        RegionWork.Job job=RegionWork.current();
        if(job==null||(!job.planning&&!job.snapshotReads))return null;
        int x=BlockPos.getX(pos)>>4,z=BlockPos.getZ(pos)>>4;
        long key=((long)x<<32)|(z&0xffffffffL);
        return job.memo(this,key,() -> {
            FoliaOriginalBreak origin=job.world==this&&!job.sourceHandled&&job.original instanceof FoliaOriginalBreak?(FoliaOriginalBreak)job.original:null;
            // Refresh the chunk, preserving leaf-distance rules from before
            // the initiating break's automatic neighbor updates.
            FoliaChunkCapture before=origin==null?null:origin.beforeBreak(x,z);
            FoliaChunkCapture chunk=call(pos,() -> new FoliaChunkCapture(getWorld(),x,z,before));
            if(job.planning)job.validateWith(() -> call(pos,() -> chunk.unchanged(origin==null?null:origin.pos)));
            return chunk;
        });
    }
    private BlockData data(long pos){
        FoliaOriginalBreak original=original(pos);
        if(original!=null)return original.chunk.data(pos);
        FoliaChunkCapture capture=capture(pos);
        return capture==null?null:capture.data(pos);
    }
    private void mutate(long pos,Runnable action){
        RegionWork.Job job=RegionWork.current();
        if(job!=null){job.planning=false;job.invalidate(this);}
        call(pos,() -> {action.run();return null;});
    }
    @Override public String material(long pos){if(RegionWork.unavailable(this,pos))return "unknown";BlockData data=data(pos);return data==null?call(pos,() -> super.material(pos)):data.getMaterial().name();}
    @Override public boolean isAir(long pos){if(RegionWork.unavailable(this,pos))return false;BlockData data=data(pos);return data==null?call(pos,() -> super.isAir(pos)):data.getMaterial().name().endsWith("AIR");}
    @Override public boolean matches(long pos,IBlockDefinition definition){
        if(RegionWork.unavailable(this,pos))return false;
        BlockData data=data(pos);
        if(data==null)return call(pos,() -> super.matches(pos,definition));
        BukkitBlockDefinition block=(BukkitBlockDefinition)definition;
        if(block.material!=null&&block.type()!=data.getMaterial())return false;
        if(!block.matchesPersistent(data instanceof Leaves?((Leaves)data).isPersistent():null))return false;
        if(block.nbt==null)return true;
        FoliaOriginalBreak origin=original(pos);
        return block.matchesNbt(BukkitConnector.nbt,origin==null?capture(pos).nbt(pos):origin.chunk.nbt(pos));
    }
    @Override public BlockAxis getBlockAxis(long pos){if(RegionWork.unavailable(this,pos))return null;BlockData data=data(pos);return data==null?call(pos,() -> super.getBlockAxis(pos)):data instanceof Orientable?BlockAxis.valueOf(((Orientable)data).getAxis().name()):null;}
    @Override public int getLeafDistance(long pos){if(RegionWork.unavailable(this,pos))return -1;BlockData data=data(pos);return data==null?call(pos,() -> super.getLeafDistance(pos)):data instanceof Leaves?((Leaves)data).getDistance():-1;}
    @Override public String getBiome(long pos){if(RegionWork.unavailable(this,pos))return "unknown";FoliaChunkCapture chunk=capture(pos);return chunk==null?call(pos,() -> super.getBiome(pos)):chunk.biome(pos);}
    @Override public BlockSnapshot snapshot(long pos){FoliaOriginalBreak origin=original(pos);if(origin!=null)return origin.chunk.block(pos);FoliaChunkCapture chunk=capture(pos);return chunk==null?call(pos,() -> super.snapshot(pos)):chunk.block(pos);}
    @Override public boolean isPassable(long pos){if(RegionWork.unavailable(this,pos))return false;return call(pos,() -> super.isPassable(pos));}
    @Override public Collection<IItemConnector> getDrops(long pos,IItemConnector tool,IPlayerConnector player){FoliaOriginalBreak origin=original(pos);return origin==null?call(pos,() -> super.getDrops(pos,tool,player)):origin.drops(tool);}
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){LongConsumer nativeEffect=super.prepareEffect(effect);return pos -> call(pos,() -> {nativeEffect.accept(pos);return null;});}
    @Override public boolean isUnchanged(long pos,BlockSnapshot expected){
        if(RegionWork.current()==null)return true;
        boolean initiating=original(pos)!=null;
        return call(pos,() -> initiating?super.isAir(pos):expected.matches(super.snapshot(pos)));
    }
    @Override public boolean removeBlock(long pos,BlockSnapshot expected){
        if(RegionWork.current()==null){super.removeBlock(pos);return true;}
        boolean initiating=original(pos)!=null;
        boolean removed=call(pos,() -> {
            if(initiating?!super.isAir(pos):!expected.matches(super.snapshot(pos)))return false;
            super.removeBlock(pos);return true;
        });
        RegionWork.Job job=RegionWork.current();
        if(job!=null){job.planning=false;job.invalidate(this);if(removed&&job.world==this&&job.origin==pos)job.sourceHandled=true;}
        return removed;
    }
    @Override public void removeBlock(long pos){mutate(pos,() -> super.removeBlock(pos));RegionWork.Job job=RegionWork.current();if(job!=null&&job.world==this&&job.origin==pos)job.sourceHandled=true;}
    @Override public void setBlock(long pos,BlockSnapshot data){mutate(pos,() -> super.setBlock(pos,data));}
    @Override public void setBlock(long pos,IBlockDefinition definition){mutate(pos,() -> super.setBlock(pos,definition));}
    @Override public void dropItem(long pos,IItemConnector item){call(pos,() -> {super.dropItem(pos,item);return null;});}
    @Override public void dropItem(long pos,IItemConnector item,IPlayerConnector player){call(pos,() -> {super.dropItem(pos,item,player);return null;});}
    @Override public boolean sendBlockBreakEvent(long pos,IPlayerConnector player){return call(pos,() -> super.sendBlockBreakEvent(pos,player));}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY,BlockSnapshot data,FallVector velocity,BiConsumer<Long,Float> impact,LongConsumer failed){
        return RegionWork.falling((hit,fail) -> call(pos,() -> super.spawnFallingBlock(pos,feetY,data,velocity,hit,fail)),impact,failed);
    }
}
