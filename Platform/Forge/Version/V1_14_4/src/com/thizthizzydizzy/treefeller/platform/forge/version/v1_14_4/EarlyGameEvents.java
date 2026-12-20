package com.thizthizzydizzy.treefeller.platform.forge.version.v1_14_4;
import java.util.function.Consumer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
final class EarlyGameEvents{
    static void onTick(Runnable listener){
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if(event.phase==TickEvent.Phase.END)listener.run();
        });
    }
    static void onLogout(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> listener.accept(event.getPlayer()));
    }
}
