package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.test.FoliaTestSequences;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import java.util.Collection;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitTestPlatform;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Player;
/** Integration hooks for running the existing Core tests in a loaded Folia region. */
public final class FoliaTestPlatform extends BukkitTestPlatform{
    private final TreeFellerBukkit plugin;
    public FoliaTestPlatform(TreeFellerBukkit plugin){this.plugin=plugin;}
    @Override protected Collection<Entity> entities(World world,Location anchor){
        return world.getNearbyEntities(anchor,256,world.getMaxHeight()*2,256);
    }
    @Override public FoliaTestSequences.Hooks folia(){return new FoliaTestHooks(plugin);}
    @Override public void scheduleTest(Runnable action){
        Player player=Bukkit.getPlayerExact("testplayer");
        if(player==null)throw new IllegalStateException("Test client is not online");
        plugin.scheduling.location(player.getLocation(),1,action);
    }
    @Override public void prepareArena(String name,int minX,int minZ,int size){
        World world=Bukkit.getPlayerExact(name).getWorld();
        List<CompletableFuture<Chunk>> loads=new ArrayList<>();
        // Keep the complete fixture and its margin ticking together throughout the sequence.
        for(int x=minX>>4;x<=(minX+size-1)>>4;x++)for(int z=minZ>>4;z<=(minZ+size-1)>>4;z++){
            loads.add(world.getChunkAtAsync(x,z,true).thenApply(chunk -> {chunk.addPluginChunkTicket(plugin);return chunk;}));
        }
        try{
            CompletableFuture.allOf(loads.toArray(new CompletableFuture[0])).get(120,TimeUnit.SECONDS);
            CompletableFuture<Void> merged=new CompletableFuture<>();
            Bukkit.getGlobalRegionScheduler().runDelayed(plugin,task -> merged.complete(null),10);
            merged.get(10,TimeUnit.SECONDS);
        }catch(Exception ex){throw new IllegalStateException("Could not prepare Folia test arena",ex);}
    }
}
