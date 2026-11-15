package com.thizthizzydizzy.treefeller.platform.folia.connector;
import java.util.concurrent.CompletableFuture;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitScheduling;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
/** Folia scheduler API shared by every supported Folia version (1.19.4+). */
public final class FoliaScheduling extends BukkitScheduling{
    public FoliaScheduling(Plugin plugin){super(plugin);}
    @Override public void global(int delay,Runnable action){Bukkit.getGlobalRegionScheduler().runDelayed(plugin,task -> action.run(),Math.max(1,delay));}
    @Override public void location(Location location,int delay,Runnable action){Bukkit.getRegionScheduler().runDelayed(plugin,location,task -> action.run(),Math.max(1,delay));}
    @Override public void entity(Entity entity,int delay,Runnable action){entity.getScheduler().runDelayed(plugin,task -> action.run(),null,Math.max(1,delay));}
    @Override public void entity(Entity entity,int delay,Runnable action,Runnable retired){
        if(entity.getScheduler().runDelayed(plugin,task -> action.run(),retired,Math.max(1,delay))==null)retired.run();
    }
    @Override public void locationNow(Location location,Runnable action){Bukkit.getRegionScheduler().execute(plugin,location,action);}
    @Override public void globalAction(Runnable action){
        if(Bukkit.isGlobalTickThread()){action.run();return;}
        CompletableFuture<Void> done=new CompletableFuture<>();
        global(1,() -> {try{action.run();done.complete(null);}catch(Throwable ex){done.completeExceptionally(ex);}});
        done.join();
    }
    @Override public boolean owns(Location location){return Bukkit.isOwnedByCurrentRegion(location);}
    @Override public boolean owns(Entity entity){return Bukkit.isOwnedByCurrentRegion(entity);}
    @Override public void teleport(Entity entity,Location location){entity.teleportAsync(location);}
}
