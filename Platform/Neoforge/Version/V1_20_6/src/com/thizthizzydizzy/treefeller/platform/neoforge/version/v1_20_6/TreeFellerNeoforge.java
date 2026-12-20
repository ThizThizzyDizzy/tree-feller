package com.thizthizzydizzy.treefeller.platform.neoforge.version.v1_20_6;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgeDispatcher;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@Mod(ForgePlatform.MOD_ID)
public class TreeFellerNeoforge implements ForgePlatform{
    public TreeFellerNeoforge(){
        ForgeDispatcher.initialize(this);
    }
    @Override public String minecraftVersion(){
        try{
            return FMLLoader.versionInfo().mcVersion();
        }catch(NoSuchMethodError ignored){
            try{
                Method getCurrent = FMLLoader.class.getMethod("getCurrent");
                Object loader = getCurrent.invoke(null);
                Object info = loader.getClass().getMethod("getVersionInfo").invoke(loader);
                return (String)info.getClass().getMethod("mcVersion").invoke(info);
            }catch(ReflectiveOperationException ex){
                throw new IllegalStateException("Cannot determine NeoForge Minecraft version", ex);
            }
        }
    }
    @Override public boolean isNeoForge(){return true;}
    @Override public Path configPath(){
        return FMLPaths.CONFIGDIR.get().resolve("treefeller.conf");
    }
    @Override public boolean isModLoaded(String modId){
        try{
            return ModList.get().isLoaded(modId);
        }catch(NoSuchMethodError ignored){
            if("mcautotester".equals(modId)){
                try{
                    Class.forName("com.thizthizzydizzy.mcautotester.mod.api.MCAutoTesterAPI", false, TreeFellerNeoforge.class.getClassLoader());
                    return true;
                }catch(ClassNotFoundException ex){
                    return false;
                }
            }
            return false;
        }
    }
    @Override public void onRegisterCommands(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> listener.accept(event.getDispatcher()));
    }
    @Override public void onServerStarting(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> listener.accept(event.getServer()));
    }
    @Override public void onServerStarted(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> listener.accept(event.getServer()));
    }
    @Override public void onServerStopping(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> listener.accept(event.getServer()));
    }
    @Override public void onServerTickEnd(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> listener.accept(event.getServer()));
    }
    @Override public void onPlayerLogout(Consumer<Object> listener){
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> listener.accept(event.getEntity()));
    }
    @Override public void onServerChat(BiFunction<Object, String, Boolean> listener){
        NeoForge.EVENT_BUS.addListener((ServerChatEvent event) -> {
            if(!listener.apply(event.getPlayer(), event.getRawText()))event.setCanceled(true);
        });
    }
    @Override public void onEntityJoinLevel(BiConsumer<Object, Object> listener){
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> listener.accept(event.getEntity(), event.getLevel()));
    }
    @Override public void onBlockBreak(BlockBreakListener listener){
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, BlockEvent.BreakEvent.class, event -> {
            if(!listener.allow(event.getLevel(), event.getPlayer(), event.getPos(), event.getState())){
                event.setCanceled(true);
            }
        });
    }
    @Override public boolean fireBlockBreakEvent(Object level, Object player, Object pos, Object state){
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent((Level)level, (BlockPos)pos, (BlockState)state, (Player)player);
        NeoForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
