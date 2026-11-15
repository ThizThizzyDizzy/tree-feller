package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import org.bukkit.Chunk;
import org.bukkit.GameRule;
import org.bukkit.entity.Player;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import com.thizthizzydizzy.treefeller.core.test.FoliaTestSequences;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.World;
public final class FoliaTestHooks implements FoliaTestSequences.Hooks{
    private final TreeFellerBukkit plugin;
    private volatile World world;
    public FoliaTestHooks(TreeFellerBukkit plugin){this.plugin=plugin;}
    private World nativeWorld(){World current=world;if(current==null)world=current=Bukkit.getPlayerExact("testplayer").getWorld();return current;}
    @Override public Runnable compactView(int chunks){
        Player player=Bukkit.getPlayerExact("testplayer");
        World world=player.getWorld();
        this.world=world;
        Runnable restoreTicks=freezeRandomTicks();
        int view=player.getViewDistance(),simulation=player.getSimulationDistance(),send=player.getSendViewDistance();
        player.setViewDistance(chunks);player.setSimulationDistance(chunks);player.setSendViewDistance(chunks);
        return () -> {restoreTicks.run();player.setViewDistance(view);player.setSimulationDistance(simulation);player.setSendViewDistance(send);};
    }
    @Override public Runnable freezeRandomTicks(){
        World world=nativeWorld();
        Integer previous=world.getGameRuleValue(GameRule.RANDOM_TICK_SPEED);
        plugin.scheduling.globalAction(() -> world.setGameRule(GameRule.RANDOM_TICK_SPEED,0));
        return () -> plugin.scheduling.globalAction(() -> world.setGameRule(GameRule.RANDOM_TICK_SPEED,previous));
    }
    @Override public String serverVersion(){return Bukkit.getBukkitVersion();}
    @Override public String diagnostics(){
        Player player=Bukkit.getPlayerExact("testplayer");
        return "thread="+Thread.currentThread().getName()+", coordinator="+(RegionWork.current()!=null)+", player="+player.getLocation()+", view="+player.getViewDistance()+", simulation="+player.getSimulationDistance()+", loaded="+nativeWorld().getLoadedChunks().length;
    }
    @Override public IWorldConnector world(){return plugin.getWorldConnector(nativeWorld());}
    @Override public CompletableFuture<Void> load(int x,int z){return nativeWorld().getChunkAtAsync(x,z,true).thenAccept(chunk -> chunk.addPluginChunkTicket(plugin));}
    @Override public CompletableFuture<Void> release(int x,int z){return at(BlockPos.toPos(x*16,286,z*16),() -> {nativeWorld().getChunkAt(x,z).removePluginChunkTicket(plugin);nativeWorld().unloadChunkRequest(x,z);});}
    @Override public CompletableFuture<Void> at(long pos,Runnable action){
        CompletableFuture<Void> result=new CompletableFuture<>();
        world().execute(pos,() -> {try{action.run();result.complete(null);}catch(Throwable ex){result.completeExceptionally(ex);}});
        return result;
    }
}
