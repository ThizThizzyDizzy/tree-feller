package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitItemConnector;
import java.util.*;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
/** Captures the native initiating break without cancelling or replaying its event. */
final class FoliaOriginalBreak implements RegionWork.OriginalBreak{
    final FoliaWorldConnector world;
    final FoliaPlayerConnector player;
    final long pos;
    final FoliaChunkCapture chunk;
    private final Map<Long,FoliaChunkCapture> nearby=new HashMap<>();
    private final IItemConnector before;
    private ItemStack after;
    private final BlockBreakEvent event;
    private boolean cancelled;
    private final int slot;
    private final Map<ItemStack,List<IItemConnector>> drops=new HashMap<>();
    private final List<IItemConnector> vanilla;
    FoliaOriginalBreak(FoliaWorldConnector world,FoliaPlayerConnector player,BlockBreakEvent event){
        this.world=world;this.player=player;this.event=event;
        pos=BlockPos.toPos(event.getBlock().getX(),event.getBlock().getY(),event.getBlock().getZ());
        chunk=new FoliaChunkCapture(world.getWorld(),BlockPos.getX(pos)>>4,BlockPos.getZ(pos)>>4);
        nearby.put(chunkKey(chunk.chunkX,chunk.chunkZ),chunk);
        // Neighbor leaf metadata can update as soon as vanilla removes the
        // initiating block. Capture already-loaded, owned neighbors as well.
        for(int x=chunk.chunkX-1;x<=chunk.chunkX+1;x++)for(int z=chunk.chunkZ-1;z<=chunk.chunkZ+1;z++){
            if(x==chunk.chunkX&&z==chunk.chunkZ)continue;
            if(world.getWorld().isChunkLoaded(x,z)&&world.canAccess(BlockPos.toPos(x*16,BlockPos.getY(pos),z*16)))
                nearby.put(chunkKey(x,z),new FoliaChunkCapture(world.getWorld(),x,z));
        }
        slot=player.getPlayer().getInventory().getHeldItemSlot();
        before=player.getTool().copyForDrops(true,true);
        for(boolean fortune:new boolean[]{false,true})for(boolean silk:new boolean[]{false,true}){
            IItemConnector tool=before.copyForDrops(fortune,silk);
            drops.put(((BukkitItemConnector)tool).getStack().clone(),new ArrayList<>(world.getDrops(pos,tool,player)));
        }
        vanilla=!event.isDropItems()||Boolean.FALSE.equals(world.getWorld().getGameRuleValue(GameRule.DO_TILE_DROPS))||player.getPlayer().getGameMode()==GameMode.CREATIVE?Collections.emptyList():copy(drops.get(((BukkitItemConnector)before).getStack()));
        event.setDropItems(false);
    }
    private static List<IItemConnector> copy(List<IItemConnector> source){
        List<IItemConnector> result=new ArrayList<>();for(IItemConnector item:source)result.add(item.copyForDrops(true,true));return result;
    }
    private static long chunkKey(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    FoliaChunkCapture beforeBreak(int x,int z){return nearby.get(chunkKey(x,z));}
    List<IItemConnector> drops(IItemConnector tool){
        List<IItemConnector> captured=drops.get(((BukkitItemConnector)tool).getStack());
        if(captured==null)throw new IllegalStateException("Drop tool changed during deferred planning");
        return copy(captured);
    }
    @Override public IItemConnector tool(){return before.copyForDrops(true,true);}
    @Override public void afterVanilla(){cancelled=event.isCancelled();after=((BukkitItemConnector)player.getTool()).getStack().clone();}
    @Override public IItemConnector afterTool(){return new BukkitItemConnector(after.clone());}
    @Override public boolean toolUnchanged(){
        if(cancelled)return false;
        return player.call(() -> {
            if(player.getPlayer().getInventory().getHeldItemSlot()!=slot||!after.equals(((BukkitItemConnector)player.nativeTool()).getStack()))return false;
            IItemConnector normalized=before.copyForDrops(true,true);
            if(after.getType().name().endsWith("AIR"))return ((BukkitItemConnector)before).getStack().isSimilar(after)
                    ||before.getCount()==1&&before.getMaxDurability()>0&&before.getCurrentDurability()<=1;
            normalized.setDamage(afterTool().getMaxDurability()-afterTool().getCurrentDurability());
            return ((BukkitItemConnector)normalized).getStack().isSimilar(after);
        });
    }
    @Override public void refused(){if(cancelled||event.isCancelled())return;world.call(pos,() -> {for(IItemConnector item:vanilla)world.dropItem(pos,item);return null;});}
}
