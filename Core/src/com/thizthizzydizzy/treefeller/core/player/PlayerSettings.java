package com.thizthizzydizzy.treefeller.core.player;
import java.util.concurrent.ConcurrentHashMap;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.section.TriggerConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import java.util.HashMap;
import java.util.Map;
public class PlayerSettings{
    private static final Map<IPlayerConnector, PlayerSettings> playerSettings = new ConcurrentHashMap<>();
    public static PlayerSettings get(IPlayerConnector player){
        return playerSettings.computeIfAbsent(player, PlayerSettings::new);
    }
    private final IPlayerConnector player;
    private boolean toggleState;
    private HashMap<TriggerConfiguration, Long> cooldowns = new HashMap<>();
    private PlayerSettings(IPlayerConnector player){
        this.player = player;
        toggleState = TreeFellerCore.config.global.trigger.default_enabled;
        com.thizthizzydizzy.treefeller.core.message.TreeFellerMessages.checks(player,"global","trigger").check("default_enabled",toggleState,toggleState);
    }
    public synchronized boolean isToggledOn(){
        return toggleState;
    }
    public synchronized void setToggledOn(boolean enabled){
        toggleState = enabled;
    }
    public synchronized void startCooldown(TriggerConfiguration config){
        if(config!=null&&config.cooldown!=null&&config.cooldown>0)cooldowns.put(config, System.currentTimeMillis());
    }
    public synchronized long remainingCooldown(TriggerConfiguration config){
        Long started=cooldowns.get(config);
        return started==null||config==null||config.cooldown==null?0:Math.max(0,config.cooldown*50L-(System.currentTimeMillis()-started));
    }
    public synchronized boolean isOnCooldown(TriggerConfiguration config){
        Long cooldown = cooldowns.get(config);
        if(cooldown==null)return false;
        return config.cooldown!=null&&config.cooldown>0&&System.currentTimeMillis()-cooldown<config.cooldown*50L;
    }
}
