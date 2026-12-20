package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
@Mod(modid = ForgePlatform.MOD_ID, name = "Tree Feller", version = "2.0.0", acceptableRemoteVersions = "*")
public class TreeFellerForge{
    static Path configPath = Paths.get("config", "treefeller.conf");
    static Forge17Backend backend;
    private MinecraftServer currentServer;
    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event){
        configPath = event.getModConfigurationDirectory().toPath().resolve("treefeller.conf");
        backend = new Forge17Backend();
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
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
        if(!backend.onBlockBreak((WorldServer)event.world, (EntityPlayerMP)event.getPlayer(), event.x, event.y, event.z)){
            event.setCanceled(true);
        }
    }
    static boolean isModLoaded(String modId){
        return Loader.isModLoaded(modId);
    }
    static boolean fireBlockBreak(WorldServer world, EntityPlayerMP player, int x, int y, int z){
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(x, y, z, world, world.func_147439_a(x, y, z), world.func_72805_g(x, y, z), player);
        MinecraftForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }
}
