package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod(modid = ForgePlatform.MOD_ID, name = "Tree Feller", version = "2.0.0", acceptableRemoteVersions = "*")
public class TreeFellerForge{
    static Path configPath = Paths.get("config", "treefeller.conf");
    static Forge18Backend backend;
    private MinecraftServer currentServer;
    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event){
        configPath = event.getModConfigurationDirectory().toPath().resolve("treefeller.conf");
        backend = new Forge18Backend();
        MinecraftForge.EVENT_BUS.register(this);
        if(FMLCommonHandler.instance().bus()!=MinecraftForge.EVENT_BUS){
            FMLCommonHandler.instance().bus().register(this);
        }
    }
    @Mod.EventHandler
    public void onServerAboutToStart(FMLServerAboutToStartEvent event){
        currentServer = event.getServer();
        backend.onServerStarting(currentServer);
    }
    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event){
        event.registerServerCommand(backend.controls.command());
    }
    @Mod.EventHandler
    public void onServerStarted(FMLServerStartedEvent event){
        backend.onServerStarted();
    }
    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent event){
        backend.onServerStopping(currentServer);
        currentServer = null;
    }
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event){
        if(event.phase==TickEvent.Phase.END && currentServer!=null)backend.onServerTick(currentServer);
    }
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.player instanceof EntityPlayerMP)backend.onPlayerLogout((EntityPlayerMP)event.player);
    }
    @SubscribeEvent
    public void onServerChat(ServerChatEvent event){
        if(!backend.controls.onChat(event.player, event.message))event.setCanceled(true);
    }
    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event){
        if(!event.world.field_72995_K && event.world instanceof WorldServer){
            backend.onWorldUnload((WorldServer)event.world);
        }
    }
    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event){
        if(!event.world.field_72995_K && event.world instanceof WorldServer && event.entity instanceof EntityItem){
            backend.onItemSpawn((WorldServer)event.world, (EntityItem)event.entity);
        }
    }
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBlockBreak(BlockEvent.BreakEvent event){
        if(event.world.field_72995_K || !(event.world instanceof WorldServer) || !(event.getPlayer() instanceof EntityPlayerMP))return;
        BlockPos pos = event.pos;
        if(!backend.onBlockBreak((WorldServer)event.world, (EntityPlayerMP)event.getPlayer(), pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p())){
            event.setCanceled(true);
        }
    }
    static boolean isModLoaded(String modId){
        return Loader.isModLoaded(modId);
    }
    static boolean fireBlockBreak(WorldServer world, EntityPlayerMP player, BlockPos pos){
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(world, pos, world.func_180495_p(pos), player);
        MinecraftForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
