package com.thizthizzydizzy.treefeller.platform.fabric.core;
import com.thizthizzydizzy.treefeller.core.control.CommandPermission;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
public final class FabricPermissions{
    private static final Map<UUID, Map<String, Boolean>> overrides = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> commandDefaults = new HashMap<>();
    static{
        for(CommandPermission permission : CommandPermission.values()){
            commandDefaults.put(permission.node(), permission.publicByDefault);
        }
    }
    private FabricPermissions(){}
    public static boolean hasPermission(UUID playerId, boolean operator, String permission){
        Map<String, Boolean> map = overrides.get(playerId);
        if(map!=null){
            Boolean explicit = map.get(permission);
            if(explicit!=null)return explicit;
            Boolean wildcard = map.get("*");
            if(wildcard!=null){
                if(wildcard)return true;
                return Boolean.TRUE.equals(commandDefaults.get(permission));
            }
        }
        if(operator)return true;
        return Boolean.TRUE.equals(commandDefaults.get(permission));
    }
    public static Runnable apply(UUID playerId, Map<String, Boolean> values){
        Map<String, Boolean> map = overrides.computeIfAbsent(playerId, id -> new ConcurrentHashMap<>());
        Map<String, Boolean> previous = new LinkedHashMap<>();
        for(Map.Entry<String, Boolean> entry : values.entrySet()){
            String key = entry.getKey();
            previous.put(key, map.get(key));
            if(entry.getValue()==null)map.remove(key);
            else map.put(key, entry.getValue());
        }
        return () -> {
            for(Map.Entry<String, Boolean> entry : previous.entrySet()){
                if(entry.getValue()==null)map.remove(entry.getKey());
                else map.put(entry.getKey(), entry.getValue());
            }
            if(map.isEmpty())overrides.remove(playerId, map);
        };
    }
    public static void forget(UUID playerId){
        overrides.remove(playerId);
    }
}
