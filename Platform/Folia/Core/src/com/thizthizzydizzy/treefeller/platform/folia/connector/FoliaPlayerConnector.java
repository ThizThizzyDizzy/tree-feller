package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitPlayerConnector;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.bukkit.entity.Player;
/** Native player ownership hand-offs, with one immutable inventory read per coordinator phase. */
public final class FoliaPlayerConnector extends BukkitPlayerConnector{
    private final TreeFellerBukkit plugin;
    public FoliaPlayerConnector(TreeFellerBukkit plugin,Player player){super(player);this.plugin=plugin;}
    @Override public boolean ownsThread(){return plugin.scheduling.owns(getPlayer());}
    @Override public boolean canAccess(){return RegionWork.current()!=null||ownsThread();}
    @Override public <T> T call(Supplier<T> action){
        if(ownsThread())return action.get();
        if(RegionWork.current()==null)throw new IllegalStateException("Player state requires its owning thread");
        RegionWork.Job owner=RegionWork.current();
        CompletableFuture<T> done=new CompletableFuture<>();
        plugin.scheduling.entity(getPlayer(),1,() -> {try{if(!owner.valid())throw new IllegalStateException("Felling coordinator closed");done.complete(action.get());}catch(Throwable ex){done.completeExceptionally(ex);}},
            () -> done.completeExceptionally(new IllegalStateException("Player retired during felling")));
        return RegionWork.await(done);
    }
    private <T> T read(Object key,Supplier<T> action){
        RegionWork.Job job=RegionWork.current();return job==null?call(action):job.memo(this,key,() -> call(action));
    }
    private void write(Runnable action){call(() -> {action.run();return null;});RegionWork.Job job=RegionWork.current();if(job!=null)job.invalidate(this);}
    @Override public void execute(Runnable action){
        if(ownsThread())action.run();
        else if(RegionWork.current()!=null)call(() -> {action.run();return null;});
        else plugin.scheduling.entity(getPlayer(),1,action);
    }
    private void output(Runnable action){if(!plugin.isEnabled())return;if(ownsThread())action.run();else plugin.scheduling.entity(getPlayer(),1,action);}
    IItemConnector nativeTool(){return super.getTool();}
    @Override public IItemConnector getTool(){
        RegionWork.Job job=RegionWork.current();
        if(job==null)return call(() -> super.getTool());
        if(job.player==this&&job.original!=null&&!job.toolApplied)return job.original.tool();
        return read("tool",() -> super.getTool().copyForDrops(true,true));
    }
    @Override public void setTool(IItemConnector item){
        RegionWork.Job job=RegionWork.current();
        RegionWork.preserveVanillaToolChange(item);
        write(() -> {
            if(job!=null&&job.player==this&&job.original!=null&&!job.toolApplied&&!job.original.toolUnchanged())
                throw new IllegalStateException("Held item changed before applying the felling cost");
            super.setTool(item);
        });
        if(job!=null&&job.player==this)job.toolApplied=true;
    }
    private List<IItemConnector> inventory(){return read("inventory",() -> {List<IItemConnector> result=new ArrayList<>();for(int i=0;i<super.inventorySize();i++)result.add(super.inventoryItem(i).copyForDrops(true,true));return result;});}
    @Override public int inventorySize(){return RegionWork.current()==null?call(() -> super.inventorySize()):inventory().size();}
    @Override public IItemConnector inventoryItem(int slot){return RegionWork.current()==null?call(() -> super.inventoryItem(slot)):inventory().get(slot);}
    @Override public void setInventoryItem(int slot,IItemConnector item){write(() -> super.setInventoryItem(slot,item));}
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){return call(() -> super.giveItems(item));}
    @Override public FallVector position(){return read("position",() -> super.position());}
    @Override public float getFoodLevel(){return read("getFoodLevel",() -> super.getFoodLevel());}
    @Override public float getSaturationLevel(){return read("getSaturationLevel",() -> super.getSaturationLevel());}
    @Override public float getExhaustion(){return read("getExhaustion",() -> super.getExhaustion());}
    @Override public float getHealth(){return read("getHealth",() -> super.getHealth());}
    @Override public float getMaxHealth(){return read("getMaxHealth",() -> super.getMaxHealth());}
    @Override public PlayerGameMode getGameMode(){return read("getGameMode",() -> super.getGameMode());}
    @Override public boolean isSneaking(){return read("isSneaking",() -> super.isSneaking());}
    @Override public boolean hasPermission(String permission){return read("permission:"+permission,() -> super.hasPermission(permission));}
    @Override public void setFoodLevel(int food){write(() -> super.setFoodLevel(food));}
    @Override public void setSaturationLevel(float saturation){write(() -> super.setSaturationLevel(saturation));}
    @Override public void setExhaustion(float exhaustion){write(() -> super.setExhaustion(exhaustion));}
    @Override public void setHealth(float health){write(() -> super.setHealth(health));}
    @Override public void damage(float damage){write(() -> super.damage(damage));}
    @Override public void sendMessage(String message){output(() -> super.sendMessage(message));}
    @Override public void sendActionbar(String message){output(() -> super.sendActionbar(message));}
    @Override public void debugOverlay(IWorldConnector world,long pos,OverlayMark mark,String material){output(() -> super.debugOverlay(world,pos,mark,material));}
    @Override public void debugRestore(IWorldConnector world,long pos){output(() -> super.debugRestore(world,pos));}
}
