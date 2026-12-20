package com.thizthizzydizzy.treefeller.platform.forge.version.v1_21_8;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgeDispatcher;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
@Mod(ForgePlatform.MOD_ID)
public class TreeFellerForge implements ForgePlatform{
    public TreeFellerForge(FMLJavaModLoadingContext context){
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
        try{
            return ModList.get().isLoaded(modId);
        }catch(NoSuchMethodError ignored){
            if("mcautotester".equals(modId)){
                try{
                    Class.forName("com.thizthizzydizzy.mcautotester.mod.api.MCAutoTesterAPI", false, TreeFellerForge.class.getClassLoader());
                    return true;
                }catch(ClassNotFoundException ex){
                    return false;
                }
            }
            return false;
        }
    }
    @Override public void onRegisterCommands(Consumer<Object> listener){
        RegisterCommandsEvent.BUS.addListener(event -> listener.accept(event.getDispatcher()));
    }
    @Override public void onServerStarting(Consumer<Object> listener){
        ServerAboutToStartEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }
    @Override public void onServerStarted(Consumer<Object> listener){
        ServerStartedEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }
    @Override public void onServerStopping(Consumer<Object> listener){
        ServerStoppingEvent.BUS.addListener(event -> listener.accept(event.getServer()));
    }
    @Override public void onServerTickEnd(Consumer<Object> listener){
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> listener.accept(event.getServer()));
    }
    @Override public void onPlayerLogout(Consumer<Object> listener){
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> listener.accept(event.getEntity()));
    }
    @Override public void onServerChat(BiFunction<Object, String, Boolean> listener){
        ServerChatEvent.BUS.addListener(event -> !listener.apply(event.getPlayer(), event.getRawText()));
    }
    @Override public void onEntityJoinLevel(BiConsumer<Object, Object> listener){
        EntityJoinLevelEvent.BUS.addListener((Consumer<EntityJoinLevelEvent>)event -> listener.accept(event.getEntity(), event.getLevel()));
    }
    @Override public void onBlockBreak(BlockBreakListener listener){
        BlockEvent.BreakEvent.BUS.addListener(Priority.LOW, event -> {
            if(event.getResult().isDenied())return false;
            if(!listener.allow(event.getLevel(), event.getPlayer(), event.getPos(), event.getState())){
                event.setResult(Result.DENY);
                return true;
            }
            return false;
        });
    }
    @Override public boolean fireBlockBreakEvent(Object level, Object player, Object pos, Object state){
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent((Level)level, (BlockPos)pos, (BlockState)state, (Player)player, Result.DEFAULT);
        return !BlockEvent.BreakEvent.BUS.post(event) && !event.getResult().isDenied();
    }
}
