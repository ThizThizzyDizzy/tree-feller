package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitFallingBlock;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.util.BoundingBox;
/** Native entity calls are routed through the entity scheduler, including retirement. */
public final class FoliaFallingBlock extends BukkitFallingBlock{
    private final TreeFellerBukkit plugin;
    private volatile Location last;
    private volatile BoundingBox bounds;
    public FoliaFallingBlock(TreeFellerBukkit plugin,FallingBlock entity,BiConsumer<Long,Float> impact,LongConsumer failed){
        super(entity,impact,failed);this.plugin=plugin;last=entity.getLocation();bounds=entity.getBoundingBox();
    }
    private void capture(){last=entity.getLocation();bounds=entity.getBoundingBox();}
    @Override public void impact(long pos){capture();super.impact(pos);}
    @Override public void failed(){capture();super.failed();}
    private <T> T call(Supplier<T> action){
        if(plugin.scheduling.owns(entity)){capture();return action.get();}
        if(RegionWork.current()==null)throw new IllegalStateException("Falling entity requires its owning thread");
        CompletableFuture<T> result=new CompletableFuture<>();
        Runnable run=() -> {try{capture();result.complete(action.get());}catch(Throwable ex){result.completeExceptionally(ex);}};
        plugin.scheduling.entity(entity,1,run,() -> plugin.scheduling.locationNow(last,run));
        return RegionWork.await(result);
    }
    @Override public void schedule(int delay,Runnable action){schedule(delay,action,() -> {});}
    @Override public void schedule(int delay,Runnable action,Runnable retired){
        Runnable[] completion=RegionWork.wrap(action,retired);
        plugin.scheduling.entity(entity,delay,completion[0],() -> plugin.scheduling.locationNow(last,completion[1]));
    }
    @Override public boolean alive(){return call(() -> super.alive());}
    @Override public FallVector position(){return call(() -> super.position());}
    @Override public FallVector velocity(){return call(() -> super.velocity());}
    @Override public void hold(FallVector position){call(() -> {if(super.alive())super.hold(position);return null;});}
    @Override public void release(FallVector velocity){call(() -> {if(super.alive())super.release(velocity);return null;});}
    @Override public void keepAlive(){call(() -> {if(super.alive())super.keepAlive();return null;});}
    @Override public void remove(){if(RegionWork.current()!=null)call(() -> {super.remove();return null;});else super.remove();}
    @Override public void damageOverlappingEntities(float amount){
        if(plugin.scheduling.owns(entity)){super.damageOverlappingEntities(amount);return;}
        Runnable damage=() -> {
            for(Entity target:last.getWorld().getNearbyEntities(bounds))if(target instanceof LivingEntity){
                Runnable hit=() -> ((LivingEntity)target).damage(amount,entity);
                if(plugin.scheduling.owns(target))hit.run();else plugin.scheduling.entity(target,1,hit);
            }
        };
        if(plugin.scheduling.owns(last))damage.run();else plugin.scheduling.locationNow(last,damage);
    }
}
