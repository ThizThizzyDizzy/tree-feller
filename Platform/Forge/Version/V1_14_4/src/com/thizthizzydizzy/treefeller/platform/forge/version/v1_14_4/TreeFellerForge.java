package com.thizthizzydizzy.treefeller.platform.forge.version.v1_14_4;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgeDispatcher;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.versions.mcp.MCPVersion;
@Mod(ForgePlatform.MOD_ID)
public class TreeFellerForge implements ForgePlatform{
    private final boolean legacyEvents = MCPVersion.getMCVersion().equals("1.14.2") || MCPVersion.getMCVersion().equals("1.14.3");
    private MinecraftServer currentServer;
    public TreeFellerForge(){
        ForgeDispatcher.initialize(this);
    }
    @Override public String minecraftVersion(){
        return MCPVersion.getMCVersion();
    }
    @Override public boolean isNeoForge(){return false;}
    @Override public Path configPath(){
        return FMLPaths.CONFIGDIR.get().resolve("treefeller.conf");
    }
    @Override public boolean isModLoaded(String modId){
        return ModList.get().isLoaded(modId);
    }
    @Override public void onRegisterCommands(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((FMLServerStartingEvent event) -> listener.accept(event.getCommandDispatcher()));
    }
    @Override public void onServerStarting(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((FMLServerAboutToStartEvent event) -> {
            currentServer = event.getServer();
            listener.accept(currentServer);
        });
    }
    @Override public void onServerStarted(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((FMLServerStartedEvent event) -> {
            currentServer = event.getServer();
            listener.accept(currentServer);
        });
    }
    @Override public void onServerStopping(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((FMLServerStoppingEvent event) -> {
            listener.accept(event.getServer());
            currentServer = null;
        });
    }
    @Override public void onServerTickEnd(Consumer<Object> listener){
        if(legacyEvents)EarlyGameEvents.onTick(() -> tick(listener));
        else CurrentGameEvents.onTick(() -> tick(listener));
    }
    private void tick(Consumer<Object> listener){
        if(currentServer!=null)listener.accept(currentServer);
    }
    @Override public void onPlayerLogout(Consumer<Object> listener){
        if(legacyEvents)EarlyGameEvents.onLogout(listener);
        else CurrentGameEvents.onLogout(listener);
    }
    private static class CurrentGameEvents{
        static void onTick(Runnable listener){
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
                if(event.phase==TickEvent.Phase.END)listener.run();
            });
        }
        static void onLogout(Consumer<Object> listener){
            MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> listener.accept(event.getPlayer()));
        }
    }
    @Override public void onServerChat(BiFunction<Object, String, Boolean> listener){
        MinecraftForge.EVENT_BUS.addListener((ServerChatEvent event) -> {
            if(!listener.apply(event.getPlayer(), event.getMessage()))event.setCanceled(true);
        });
    }
    @Override public void onEntityJoinLevel(BiConsumer<Object, Object> listener){
        MinecraftForge.EVENT_BUS.addListener((EntityJoinWorldEvent event) -> listener.accept(event.getEntity(), event.getWorld()));
    }
    @Override public void onBlockBreak(BlockBreakListener listener){
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, false, BlockEvent.BreakEvent.class, event -> {
            if(!listener.allow(event.getWorld(), event.getPlayer(), event.getPos(), event.getState())){
                event.setCanceled(true);
            }
        });
    }
    @Override public boolean fireBlockBreakEvent(Object level, Object player, Object pos, Object state){
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent((World)level, (BlockPos)pos, (BlockState)state, (PlayerEntity)player);
        MinecraftForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
