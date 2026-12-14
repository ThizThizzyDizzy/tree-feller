package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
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
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
public class FabricBackendV26 implements FabricBackend{
    interface BreakHook{
        boolean allow(ServerLevel level, ServerPlayer player, net.minecraft.core.BlockPos pos);
    }
    interface ItemSpawnHook{
        void onSpawn(ServerLevel level, ItemEntity entity);
    }
    private static final Field PICKUP_DELAY_FIELD;
    static{
        Field found = null;
        try{
            found = ItemEntity.class.getDeclaredField("pickupDelay");
            found.setAccessible(true);
        }catch(NoSuchFieldException ignored){}
        PICKUP_DELAY_FIELD = found;
    }
    static FabricBackendV26 instance;
    static int internalChanges;
    MinecraftServer server;
    FabricConnectorV26 connector;
    final FabricControlsV26 controls = new FabricControlsV26(this);
    final Map<UUID, FabricFallingBlockV26> falling = new HashMap<>();
    final Map<UUID, FabricPlayerConnectorV26> players = new HashMap<>();
    final Map<ServerLevel, FabricWorldConnectorV26> worlds = new HashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override public void initialize(){
        instance = this;
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> controls.registerCommands(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(srv -> {
            this.server = srv;
            FabricMaterialsV26.initialize();
            TreeFellerCore.initialize(connector = new FabricConnectorV26(this));
            if(TreeFellerFabric.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new FabricTestPlatformV26(this));
            }
        });
        ServerLifecycleEvents.SERVER_STARTED.register(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> {
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(FabricFallingBlockV26 block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
            }
            if(connector!=null)connector.tasks.close();
            RegionWork.close();
            TreeFellerCompatibility.close();
            TreeFellerDebugger.clearAll();
            players.clear();
            worlds.clear();
            falling.clear();
            noPickupPlayers.clear();
            this.server = null;
        });
        ServerTickEvents.END_SERVER_TICK.register(srv -> {
            if(connector!=null)connector.tasks.tick();
            if(!noPickupPlayers.isEmpty()){
                for(UUID playerId : noPickupPlayers){
                    ServerPlayer player = srv.getPlayerList().getPlayer(playerId);
                    if(player==null)continue;
                    for(ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(3.0))){
                        if(!item.isRemoved() && canPickupSoon(item))item.setPickUpDelay(20);
                    }
                }
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, srv) -> {
            UUID id = handler.player.getUUID();
            FabricPermissions.forget(id);
            controls.forget(id);
            FabricPlayerConnectorV26 removed = players.remove(id);
            if(removed!=null)TreeFellerDebugger.clear(removed);
        });
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) ->
                controls.onChat(sender, message.signedContent()));
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if(entity instanceof ItemEntity){
                ItemEntity item = (ItemEntity)entity;
                if(!noPickupPlayers.isEmpty() && canPickupSoon(item)){
                    for(UUID playerId : noPickupPlayers){
                        ServerPlayer player = server==null ? null : server.getPlayerList().getPlayer(playerId);
                        if(player!=null && player.level()==world && player.distanceToSqr(item)<=9.0){
                            item.setPickUpDelay(20);
                            break;
                        }
                    }
                }
                for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
            }
        });
        Identifier fellingPhase = Identifier.fromNamespaceAndPath("treefeller", "felling");
        PlayerBlockBreakEvents.BEFORE.addPhaseOrdering(Event.DEFAULT_PHASE, fellingPhase);
        PlayerBlockBreakEvents.BEFORE.register(fellingPhase, (level, player, pos, state, blockEntity) -> {
            if(!(level instanceof ServerLevel) || !(player instanceof ServerPlayer))return true;
            ServerLevel serverLevel = (ServerLevel)level;
            ServerPlayer serverPlayer = (ServerPlayer)player;
            for(BreakHook hook : breakHooks){
                if(!hook.allow(serverLevel, serverPlayer, pos))return false;
            }
            if(internalChanges>0)return true;
            FabricPlayerConnectorV26 actor = player(serverPlayer);
            ItemStack previousTool = actor.breakingTool;
            actor.breakingTool = serverPlayer.getMainHandItem().copy();
            try{
                TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(serverLevel), BlockPos.toPos(pos.getX(), pos.getY(), pos.getZ())));
            }finally{
                actor.breakingTool = previousTool;
            }
            BlockState after = serverLevel.getBlockState(pos);
            return after.equals(state);
        });
    }
    private static boolean canPickupSoon(ItemEntity item){
        if(PICKUP_DELAY_FIELD==null)return !item.hasPickUpDelay();
        try{return PICKUP_DELAY_FIELD.getInt(item)<=1;}
        catch(IllegalAccessException ex){return !item.hasPickUpDelay();}
    }
    FabricPlayerConnectorV26 player(ServerPlayer player){
        return players.compute(player.getUUID(), (id, old) -> old==null || old.player!=player ? new FabricPlayerConnectorV26(player) : old);
    }
    FabricWorldConnectorV26 world(ServerLevel level){
        return worlds.computeIfAbsent(level, FabricWorldConnectorV26::new);
    }
}
