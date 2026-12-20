package com.thizthizzydizzy.treefeller.platform.forge.version.v1_17_1;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgeDispatcher;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fmlserverevents.FMLServerAboutToStartEvent;
import net.minecraftforge.fmlserverevents.FMLServerStartedEvent;
import net.minecraftforge.fmlserverevents.FMLServerStoppingEvent;
@Mod(ForgePlatform.MOD_ID)
public class TreeFellerForge implements ForgePlatform{
    private MinecraftServer currentServer;
    public TreeFellerForge(){
        ForgeDispatcher.initialize(this);
    }
    @Override public String minecraftVersion(){
        return FMLLoader.versionInfo().mcVersion();
    }
    @Override public boolean isNeoForge(){return false;}
    @Override public Path configPath(){
        return FMLPaths.CONFIGDIR.get().resolve("treefeller.conf");
    }
    @Override public boolean isModLoaded(String modId){
        return ModList.get().isLoaded(modId);
    }
    @Override public void onRegisterCommands(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> listener.accept(event.getDispatcher()));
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
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if(event.phase==TickEvent.Phase.END && currentServer!=null)listener.accept(currentServer);
        });
    }
    @Override public void onPlayerLogout(Consumer<Object> listener){
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> listener.accept(event.getPlayer()));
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
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent((Level)level, (BlockPos)pos, (BlockState)state, (Player)player);
        MinecraftForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
