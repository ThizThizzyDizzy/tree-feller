package com.thizthizzydizzy.treefeller.core.breaking;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
/** Temporary vanilla-drop suppression, scoped to the player, world and position. */
public final class PendingBreaks{
    private final Map<UUID,Map<UUID,Map<Long,Object>>> entries=new HashMap<>();
    public synchronized Runnable record(UUID player,UUID world,long position){
        Map<Long,Object> positions=entries.computeIfAbsent(player,id -> new HashMap<>()).computeIfAbsent(world,id -> new HashMap<>());
        Object token=new Object();positions.put(position,token);
        return () -> expire(player,world,position,token);
    }
    public synchronized boolean hasPending(UUID player){return entries.containsKey(player);}
    public synchronized boolean contains(UUID player,UUID world,long position){
        Map<UUID,Map<Long,Object>> worlds=entries.get(player);
        Map<Long,Object> positions=worlds==null?null:worlds.get(world);
        return positions!=null&&positions.containsKey(position);
    }
    private synchronized void expire(UUID player,UUID world,long position,Object token){
        Map<UUID,Map<Long,Object>> worlds=entries.get(player);
        if(worlds==null)return;
        Map<Long,Object> positions=worlds.get(world);
        if(positions==null)return;
        positions.remove(position,token);
        if(positions.isEmpty())worlds.remove(world);
        if(worlds.isEmpty())entries.remove(player);
    }
}
