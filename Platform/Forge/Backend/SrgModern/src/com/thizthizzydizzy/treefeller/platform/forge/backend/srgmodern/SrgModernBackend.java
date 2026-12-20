package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.mojang.brigadier.CommandDispatcher;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgeBackend;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
public class SrgModernBackend implements ForgeBackend{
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
            found = ItemEntity.class.getDeclaredField("f_31986_");
            found.setAccessible(true);
        }catch(NoSuchFieldException ignored){}
        PICKUP_DELAY_FIELD = found;
    }
    static SrgModernBackend instance;
    static int internalChanges;
    ForgePlatform platform;
    MinecraftServer server;
    SrgModernConnector connector;
    final SrgModernControls controls = new SrgModernControls(this);
    final Map<UUID, SrgModernFallingBlock> falling = new HashMap<>();
    final Map<UUID, SrgModernPlayerConnector> players = new HashMap<>();
    final Map<ServerLevel, WeakReference<SrgModernWorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override @SuppressWarnings("unchecked")
    public void initialize(ForgePlatform platform){
        instance = this;
        this.platform = platform;
        SrgModernVersions.init(platform.minecraftVersion());
        platform.onRegisterCommands(dispatcher -> controls.registerCommands((CommandDispatcher<CommandSourceStack>)dispatcher));
        platform.onServerStarting(srv -> {
            this.server = (MinecraftServer)srv;
            SrgModernMaterials.initialize();
            TreeFellerCore.initialize(connector = new SrgModernConnector(this));
            if(platform.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new SrgModernTestPlatform(this));
            }
        });
        platform.onServerStarted(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        platform.onServerStopping(srv -> {
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(SrgModernFallingBlock block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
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
        platform.onServerTickEnd(srv -> {
            MinecraftServer s = (MinecraftServer)srv;
            if(connector!=null)connector.tasks.tick();
            if(!noPickupPlayers.isEmpty()){
                for(UUID playerId : noPickupPlayers){
                    ServerPlayer player = s.m_6846_().m_11259_(playerId);
                    if(player==null)continue;
                    ServerLevel level = SrgModernVersions.player.playerWorld(player);
                    for(ItemEntity item : level.m_45976_(ItemEntity.class, SrgModernVersions.player.entityBox(player).m_82400_(3.0))){
                        if(!SrgModernVersions.player.isEntityRemoved(item) && canPickupSoon(item))item.m_32010_(20);
                    }
                }
            }
        });
        platform.onPlayerLogout(playerObj -> {
            if(!(playerObj instanceof ServerPlayer))return;
            UUID id = SrgModernVersions.player.entityUuid(((ServerPlayer)playerObj));
            ForgePermissions.forget(id);
            controls.forget(id);
            SrgModernPlayerConnector removed = players.remove(id);
            if(removed!=null)TreeFellerDebugger.clear(removed);
        });
        platform.onServerChat((playerObj, message) -> {
            if(!(playerObj instanceof ServerPlayer))return true;
            return controls.onChat((ServerPlayer)playerObj, message);
        });
        platform.onEntityJoinLevel((entityObj, levelObj) -> {
            if(!(entityObj instanceof ItemEntity) || !(levelObj instanceof ServerLevel))return;
            ItemEntity item = (ItemEntity)entityObj;
            ServerLevel world = (ServerLevel)levelObj;
            if(!noPickupPlayers.isEmpty() && canPickupSoon(item)){
                for(UUID playerId : noPickupPlayers){
                    ServerPlayer player = server==null ? null : server.m_6846_().m_11259_(playerId);
                    if(player!=null && SrgModernVersions.player.playerWorld(player)==world && player.m_20280_(item)<=9.0){
                        item.m_32010_(20);
                        break;
                    }
                }
            }
            for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
        });
        platform.onBlockBreak((levelObj, playerObj, posObj, stateObj) -> {
            if(!(levelObj instanceof ServerLevel) || !(playerObj instanceof ServerPlayer))return true;
            ServerLevel serverLevel = (ServerLevel)levelObj;
            ServerPlayer serverPlayer = (ServerPlayer)playerObj;
            net.minecraft.core.BlockPos pos = (net.minecraft.core.BlockPos)posObj;
            BlockState state = (BlockState)stateObj;
            for(BreakHook hook : breakHooks){
                if(!hook.allow(serverLevel, serverPlayer, pos))return false;
            }
            if(internalChanges>0)return true;
            SrgModernPlayerConnector actor = player(serverPlayer);
            ItemStack previousTool = actor.breakingTool;
            actor.breakingTool = serverPlayer.m_21205_().m_41777_();
            try{
                TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(serverLevel), BlockPos.toPos(pos.m_123341_(), pos.m_123342_(), pos.m_123343_())));
            }finally{
                actor.breakingTool = previousTool;
            }
            BlockState after = serverLevel.m_8055_(pos);
            return after.equals(state);
        });
    }
    private static boolean canPickupSoon(ItemEntity item){
        if(PICKUP_DELAY_FIELD==null)return !item.m_32063_();
        try{return PICKUP_DELAY_FIELD.getInt(item)<=1;}
        catch(IllegalAccessException ex){return !item.m_32063_();}
    }
    SrgModernPlayerConnector player(ServerPlayer player){
        return players.compute(SrgModernVersions.player.entityUuid(player), (id, old) -> old==null || old.player!=player ? new SrgModernPlayerConnector(player) : old);
    }
    SrgModernWorldConnector world(ServerLevel level){
        WeakReference<SrgModernWorldConnector> ref = worlds.get(level);
        SrgModernWorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        SrgModernWorldConnector created = new SrgModernWorldConnector(level);
        worlds.put(level, new WeakReference<>(created));
        return created;
    }
}
