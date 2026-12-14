package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricBackend;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import com.thizthizzydizzy.treefeller.platform.fabric.core.TreeFellerFabric;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
public class FabricBackendV1_14 implements FabricBackend{
    interface BreakHook{
        boolean allow(class_3218 world, class_3222 player, class_2338 pos);
    }
    interface ItemSpawnHook{
        void onSpawn(class_3218 world, class_1542 entity);
    }
    private static final Field PICKUP_DELAY_FIELD = IntermediaryPlayerOpsV1_14.declaredField(class_1542.class, "field_7202");
    static FabricBackendV1_14 instance;
    static int internalChanges;
    MinecraftServer server;
    FabricConnectorV1_14 connector;
    final FabricControlsV1_14 controls = new FabricControlsV1_14(this);
    final Map<UUID, FabricFallingBlockV1_14> falling = new HashMap<>();
    final Map<UUID, FabricPlayerConnectorV1_14> players = new HashMap<>();
    final Map<class_3218, FabricWorldConnectorV1_14> worlds = new HashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override public void initialize(){
        instance = this;
        IntermediaryVersions.hooks.registerCommands(controls::registerCommands);
        IntermediaryVersions.hooks.registerChat(controls::onChat);
        IntermediaryVersions.hooks.registerLifecycle(
                this::onStarting,
                this::onStarted,
                this::onStopping,
                this::onEndTick,
                this::onDisconnect,
                this::onItemLoad,
                this::onBeforeBreak);
    }
    private boolean coreInitialized;
    private void onStarting(MinecraftServer srv){
        if(srv!=null)this.server = srv;
        if(coreInitialized)return;
        coreInitialized = true;
        FabricMaterialsV1_14.initialize();
        TreeFellerCore.initialize(connector = new FabricConnectorV1_14(this));
        if(TreeFellerFabric.isModLoaded("mcautotester")){
            TreeFellerTestSequences.register(new FabricTestPlatformV1_14(this));
        }
    }
    private void onStarted(MinecraftServer srv){
        this.server = srv;
        if(!coreInitialized)onStarting(srv);
        if(connector!=null)connector.registerDimensions();
    }
    private void onStopping(MinecraftServer srv){
        for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
            for(FabricFallingBlockV1_14 block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
        }
        if(connector!=null)connector.tasks.close();
        RegionWork.close();
        TreeFellerCompatibility.close();
        TreeFellerDebugger.clearAll();
        players.clear();
        worlds.clear();
        falling.clear();
        noPickupPlayers.clear();
        coreInitialized = false;
        this.server = null;
    }
    private void onEndTick(MinecraftServer srv){
        if(connector!=null)connector.tasks.tick();
        if(!noPickupPlayers.isEmpty()){
            for(UUID playerId : noPickupPlayers){
                class_3222 player = srv.method_3760().method_14602(playerId);
                if(player==null)continue;
                class_3218 world = IntermediaryVersions.player.playerWorld(player);
                for(class_1542 item : world.method_8390(class_1542.class, player.method_5829().method_1014(3.0), e -> !IntermediaryVersions.player.isEntityRemoved(e))){
                    if(canPickupSoon(item))item.method_6982(20);
                }
            }
        }
    }
    private void onDisconnect(class_3222 player){
        UUID id = player.method_5667();
        FabricPermissions.forget(id);
        controls.forget(id);
        FabricPlayerConnectorV1_14 removed = players.remove(id);
        if(removed!=null)TreeFellerDebugger.clear(removed);
    }
    private void onItemLoad(class_3218 world, class_1542 item){
        if(!noPickupPlayers.isEmpty() && server!=null && canPickupSoon(item)){
            for(UUID playerId : noPickupPlayers){
                class_3222 player = server.method_3760().method_14602(playerId);
                if(player!=null && IntermediaryVersions.player.playerWorld(player)==world && player.method_5858(item)<=9.0){
                    item.method_6982(20);
                    break;
                }
            }
        }
        for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
    }
    private boolean onBeforeBreak(class_3218 serverWorld, class_3222 serverPlayer, class_2338 pos, class_2680 state){
        for(BreakHook hook : breakHooks){
            if(!hook.allow(serverWorld, serverPlayer, pos))return false;
        }
        if(internalChanges>0)return true;
        FabricPlayerConnectorV1_14 actor = player(serverPlayer);
        class_1799 previousTool = actor.breakingTool;
        actor.breakingTool = serverPlayer.method_6047().method_7972();
        try{
            TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(serverWorld), BlockPos.toPos(pos.method_10263(), pos.method_10264(), pos.method_10260())));
        }finally{
            actor.breakingTool = previousTool;
        }
        class_2680 after = serverWorld.method_8320(pos);
        return after.equals(state);
    }
    private static boolean canPickupSoon(class_1542 item){
        if(PICKUP_DELAY_FIELD==null)return true;
        try{return PICKUP_DELAY_FIELD.getInt(item)<=1;}
        catch(IllegalAccessException ex){return true;}
    }
    FabricPlayerConnectorV1_14 player(class_3222 player){
        return players.compute(player.method_5667(), (id, old) -> old==null || old.player!=player ? new FabricPlayerConnectorV1_14(player) : old);
    }
    FabricWorldConnectorV1_14 world(class_3218 world){
        return worlds.computeIfAbsent(world, FabricWorldConnectorV1_14::new);
    }
}
