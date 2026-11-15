package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import org.bukkit.event.block.BlockBreakEvent;
/** Capture the native vanilla outcome before handing a cross-region scan to Core. */
public final class FoliaDeferredBreak{
    private FoliaDeferredBreak(){}
    public static void start(TreeFellerBukkit plugin,BlockBreakEvent event){
        FoliaWorldConnector world=(FoliaWorldConnector)plugin.getWorldConnector(event.getBlock().getWorld());
        FoliaPlayerConnector player=(FoliaPlayerConnector)plugin.getPlayerConnector(event.getPlayer());
        if(RegionWork.busy(player))return;
        FoliaOriginalBreak original=new FoliaOriginalBreak(world,player,event);
        RegionWork.fell(player,world,original.pos,original);
    }
}
