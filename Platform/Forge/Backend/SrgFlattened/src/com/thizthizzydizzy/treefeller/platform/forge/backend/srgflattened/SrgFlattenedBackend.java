package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
public class SrgFlattenedBackend implements ForgeBackend{
    interface BreakHook{
        boolean allow(ServerWorld level, ServerPlayerEntity player, net.minecraft.util.math.BlockPos pos);
    }
    interface ItemSpawnHook{
        void onSpawn(ServerWorld level, ItemEntity entity);
    }
    private static final Field PICKUP_DELAY_FIELD;
    static{
        Field found = null;
        try{
            found = ItemEntity.class.getDeclaredField("field_145804_b");
            found.setAccessible(true);
        }catch(NoSuchFieldException ignored){}
        PICKUP_DELAY_FIELD = found;
    }
    static SrgFlattenedBackend instance;
    static int internalChanges;
    ForgePlatform platform;
    MinecraftServer server;
    SrgFlattenedConnector connector;
    final SrgFlattenedControls controls = new SrgFlattenedControls(this);
    final Map<UUID, SrgFlattenedFallingBlock> falling = new HashMap<>();
    final Map<UUID, SrgFlattenedPlayerConnector> players = new HashMap<>();
    final Map<ServerWorld, WeakReference<SrgFlattenedWorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override @SuppressWarnings("unchecked")
    public void initialize(ForgePlatform platform){
        instance = this;
        this.platform = platform;
        SrgFlattenedVersions.init(platform.minecraftVersion());
        platform.onRegisterCommands(dispatcher -> controls.registerCommands((CommandDispatcher<CommandSource>)dispatcher));
        platform.onServerStarting(srv -> {
            this.server = (MinecraftServer)srv;
            SrgFlattenedMaterials.initialize();
            TreeFellerCore.initialize(connector = new SrgFlattenedConnector(this));
            if(platform.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new SrgFlattenedTestPlatform(this));
            }
        });
        platform.onServerStarted(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        platform.onServerStopping(srv -> {
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(SrgFlattenedFallingBlock block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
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
                    ServerPlayerEntity player = s.func_184103_al().func_177451_a(playerId);
                    if(player==null)continue;
                    ServerWorld level = SrgFlattenedVersions.player.playerWorld(player);
                    for(ItemEntity item : level.func_217357_a(ItemEntity.class, SrgFlattenedVersions.player.entityBox(player).func_186662_g(3.0))){
                        if(!SrgFlattenedVersions.player.isEntityRemoved(item) && canPickupSoon(item))item.func_174867_a(20);
                    }
                }
            }
        });
        platform.onPlayerLogout(playerObj -> {
            if(!(playerObj instanceof ServerPlayerEntity))return;
            UUID id = SrgFlattenedVersions.player.entityUuid(((ServerPlayerEntity)playerObj));
            ForgePermissions.forget(id);
            controls.forget(id);
            SrgFlattenedPlayerConnector removed = players.remove(id);
            if(removed!=null)TreeFellerDebugger.clear(removed);
        });
        platform.onServerChat((playerObj, message) -> {
            if(!(playerObj instanceof ServerPlayerEntity))return true;
            return controls.onChat((ServerPlayerEntity)playerObj, message);
        });
        platform.onEntityJoinLevel((entityObj, levelObj) -> {
            if(!(entityObj instanceof ItemEntity) || !(levelObj instanceof ServerWorld))return;
            ItemEntity item = (ItemEntity)entityObj;
            ServerWorld world = (ServerWorld)levelObj;
            if(!noPickupPlayers.isEmpty() && canPickupSoon(item)){
                for(UUID playerId : noPickupPlayers){
                    ServerPlayerEntity player = server==null ? null : server.func_184103_al().func_177451_a(playerId);
                    if(player!=null && SrgFlattenedVersions.player.playerWorld(player)==world && player.func_70068_e(item)<=9.0){
                        item.func_174867_a(20);
                        break;
                    }
                }
            }
            for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
        });
        platform.onBlockBreak((levelObj, playerObj, posObj, stateObj) -> {
            if(!(levelObj instanceof ServerWorld) || !(playerObj instanceof ServerPlayerEntity))return true;
            ServerWorld serverLevel = (ServerWorld)levelObj;
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity)playerObj;
            net.minecraft.util.math.BlockPos pos = (net.minecraft.util.math.BlockPos)posObj;
            BlockState state = (BlockState)stateObj;
            for(BreakHook hook : breakHooks){
                if(!hook.allow(serverLevel, serverPlayer, pos))return false;
            }
            if(internalChanges>0)return true;
            SrgFlattenedPlayerConnector actor = player(serverPlayer);
            ItemStack previousTool = actor.breakingTool;
            actor.breakingTool = serverPlayer.func_184614_ca().func_77946_l();
            try{
                TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(serverLevel), BlockPos.toPos(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p())));
            }finally{
                actor.breakingTool = previousTool;
            }
            BlockState after = serverLevel.func_180495_p(pos);
            return after.equals(state);
        });
    }
    private static boolean canPickupSoon(ItemEntity item){
        if(PICKUP_DELAY_FIELD==null)return !item.func_174874_s();
        try{return PICKUP_DELAY_FIELD.getInt(item)<=1;}
        catch(IllegalAccessException ex){return !item.func_174874_s();}
    }
    SrgFlattenedPlayerConnector player(ServerPlayerEntity player){
        return players.compute(SrgFlattenedVersions.player.entityUuid(player), (id, old) -> old==null || old.player!=player ? new SrgFlattenedPlayerConnector(player) : old);
    }
    SrgFlattenedWorldConnector world(ServerWorld level){
        WeakReference<SrgFlattenedWorldConnector> ref = worlds.get(level);
        SrgFlattenedWorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        SrgFlattenedWorldConnector created = new SrgFlattenedWorldConnector(level);
        worlds.put(level, new WeakReference<>(created));
        return created;
    }
}
