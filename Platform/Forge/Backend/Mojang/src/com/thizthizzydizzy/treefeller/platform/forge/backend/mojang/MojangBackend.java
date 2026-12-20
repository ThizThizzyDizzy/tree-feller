package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
public class MojangBackend implements ForgeBackend{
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
    static MojangBackend instance;
    static int internalChanges;
    ForgePlatform platform;
    MinecraftServer server;
    MojangConnector connector;
    final MojangControls controls = new MojangControls(this);
    final Map<UUID, MojangFallingBlock> falling = new HashMap<>();
    final Map<UUID, MojangPlayerConnector> players = new HashMap<>();
    final Map<ServerLevel, WeakReference<MojangWorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override @SuppressWarnings("unchecked")
    public void initialize(ForgePlatform platform){
        instance = this;
        this.platform = platform;
        MojangVersions.init(platform.minecraftVersion());
        platform.onRegisterCommands(dispatcher -> controls.registerCommands((CommandDispatcher<CommandSourceStack>)dispatcher));
        platform.onServerStarting(srv -> {
            this.server = (MinecraftServer)srv;
            MojangMaterials.initialize();
            TreeFellerCore.initialize(connector = new MojangConnector(this));
            if(platform.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new MojangTestPlatform(this));
            }
        });
        platform.onServerStarted(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        platform.onServerStopping(srv -> {
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(MojangFallingBlock block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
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
                    ServerPlayer player = s.getPlayerList().getPlayer(playerId);
                    if(player==null)continue;
                    ServerLevel level = MojangVersions.player.playerWorld(player);
                    for(ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(3.0))){
                        if(!item.isRemoved() && canPickupSoon(item))item.setPickUpDelay(20);
                    }
                }
            }
        });
        platform.onPlayerLogout(playerObj -> {
            if(!(playerObj instanceof ServerPlayer))return;
            UUID id = ((ServerPlayer)playerObj).getUUID();
            ForgePermissions.forget(id);
            controls.forget(id);
            MojangPlayerConnector removed = players.remove(id);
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
                    ServerPlayer player = server==null ? null : server.getPlayerList().getPlayer(playerId);
                    if(player!=null && MojangVersions.player.playerWorld(player)==world && player.distanceToSqr(item)<=9.0){
                        item.setPickUpDelay(20);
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
            MojangPlayerConnector actor = player(serverPlayer);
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
    MojangPlayerConnector player(ServerPlayer player){
        return players.compute(player.getUUID(), (id, old) -> old==null || old.player!=player ? new MojangPlayerConnector(player) : old);
    }
    MojangWorldConnector world(ServerLevel level){
        WeakReference<MojangWorldConnector> ref = worlds.get(level);
        MojangWorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        MojangWorldConnector created = new MojangWorldConnector(level);
        worlds.put(level, new WeakReference<>(created));
        return created;
    }
}
