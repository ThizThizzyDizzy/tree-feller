package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
/** Native scheduling hooks; Folia supplies region and entity implementations. */
public class BukkitScheduling{
    protected final Plugin plugin;
    public BukkitScheduling(Plugin plugin){this.plugin=plugin;}
    public void global(int delay,Runnable action){Bukkit.getScheduler().runTaskLater(plugin,action,Math.max(1,delay));}
    public void location(Location location,int delay,Runnable action){global(delay,action);}
    public void entity(Entity entity,int delay,Runnable action){global(delay,action);}
    public void locationNow(Location location,Runnable action){location(location,1,action);}
    public void globalAction(Runnable action){action.run();}
    public void entity(Entity entity,int delay,Runnable action,Runnable retired){entity(entity,delay,action);}
    public boolean owns(Location location){return true;}
    public boolean owns(Entity entity){return true;}
    public void teleport(Entity entity,Location location){entity.teleport(location);}
}
