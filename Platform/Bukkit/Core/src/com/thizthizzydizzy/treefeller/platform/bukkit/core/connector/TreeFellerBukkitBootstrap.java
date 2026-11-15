package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import java.util.function.LongConsumer;
import java.util.function.BiConsumer;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.World;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaDeferredBreak;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaFallingBlock;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaWorldConnector;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaPlayerConnector;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaTestPlatform;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaPacketConnectors;
import com.thizthizzydizzy.treefeller.platform.folia.connector.FoliaScheduling;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitApiConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitNbtConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.compatibility.BukkitCompatibilities;

/** Compiled after version projects so Core can construct their hooks directly. */
public final class TreeFellerBukkitBootstrap extends TreeFellerBukkit{
    @Override public BukkitScheduling createScheduling(){
        try{Class.forName("io.papermc.paper.threadedregions.RegionizedServer");}
        catch(ClassNotFoundException ex){return super.createScheduling();}
        return new FoliaScheduling(this);
    }
    @Override public BukkitTestPlatform createTestPlatform(){
        return scheduling instanceof FoliaScheduling
            ?new FoliaTestPlatform(this):super.createTestPlatform();
    }
    @Override public BukkitPlayerConnector createPlayerConnector(Player player){return scheduling instanceof FoliaScheduling?new FoliaPlayerConnector(this,player):super.createPlayerConnector(player);}
    @Override public BukkitWorldConnector createWorldConnector(World world){return scheduling instanceof FoliaScheduling?new FoliaWorldConnector(this,world):super.createWorldConnector(world);}
    @Override public BukkitFallingBlock createFallingBlock(FallingBlock entity,BiConsumer<Long,Float> impact,LongConsumer failed){return scheduling instanceof FoliaScheduling?new FoliaFallingBlock(this,entity,impact,failed):super.createFallingBlock(entity,impact,failed);}
    @Override public void deferBreak(BlockBreakEvent event){
        if(scheduling instanceof FoliaScheduling)FoliaDeferredBreak.start(this,event);
    }
    @Override public void registerCompatibilities(){BukkitCompatibilities.register(this);}
    @Override public BukkitPacketConnector createPacketConnector(String version){return scheduling instanceof FoliaScheduling?FoliaPacketConnectors.create(version,BukkitPacketConnectors.create(version)):BukkitPacketConnectors.create(version);}
    @Override public BukkitApiConnector createApiConnector(String version){return BukkitApiConnectors.create(version);}
    @Override public BukkitNbtConnector createNbtConnector(String version){return BukkitNbtConnectors.create(version);}
}
