package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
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
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.state.IBlockState;
public class Forge113Backend implements ForgeBackend{
    interface BreakHook{
        boolean allow(WorldServer level, EntityPlayerMP player, net.minecraft.util.math.BlockPos pos);
    }
    interface ItemSpawnHook{
        void onSpawn(WorldServer level, EntityItem entity);
    }
    private static final Field PICKUP_DELAY_FIELD;
    static{
        Field found = null;
        try{
            found = EntityItem.class.getDeclaredField("field_145804_b");
            found.setAccessible(true);
        }catch(NoSuchFieldException ignored){}
        PICKUP_DELAY_FIELD = found;
    }
    static Forge113Backend instance;
    static int internalChanges;
    ForgePlatform platform;
    MinecraftServer server;
    Forge113Connector connector;
    final Forge113Controls controls = new Forge113Controls(this);
    final Map<UUID, Forge113FallingBlock> falling = new HashMap<>();
    final Map<UUID, Forge113PlayerConnector> players = new HashMap<>();
    final Map<WorldServer, WeakReference<Forge113WorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override @SuppressWarnings("unchecked")
    public void initialize(ForgePlatform platform){
        instance = this;
        this.platform = platform;
        
        platform.onRegisterCommands(dispatcher -> controls.registerCommands((CommandDispatcher<CommandSource>)dispatcher));
        platform.onServerStarting(srv -> {
            this.server = (MinecraftServer)srv;
            Forge113Materials.initialize();
            TreeFellerCore.initialize(connector = new Forge113Connector(this));
            if(platform.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new Forge113TestPlatform(this));
            }
        });
        platform.onServerStarted(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        platform.onServerStopping(srv -> {
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(Forge113FallingBlock block : new ArrayList<>(falling.values()))block.finalizeOnUnload();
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
                    EntityPlayerMP player = s.func_184103_al().func_177451_a(playerId);
                    if(player==null)continue;
                    WorldServer level = Forge113Ops.playerWorld(player);
                    for(EntityItem item : level.func_72872_a(EntityItem.class, Forge113Ops.entityBox(player).func_186662_g(3.0))){
                        if(!Forge113Ops.isEntityRemoved(item) && canPickupSoon(item))item.func_174867_a(20);
                    }
                }
            }
        });
        platform.onPlayerLogout(playerObj -> {
            if(!(playerObj instanceof EntityPlayerMP))return;
            UUID id = Forge113Ops.entityUuid(((EntityPlayerMP)playerObj));
            ForgePermissions.forget(id);
            controls.forget(id);
            Forge113PlayerConnector removed = players.remove(id);
            if(removed!=null)TreeFellerDebugger.clear(removed);
        });
        platform.onServerChat((playerObj, message) -> {
            if(!(playerObj instanceof EntityPlayerMP))return true;
            return controls.onChat((EntityPlayerMP)playerObj, message);
        });
        platform.onEntityJoinLevel((entityObj, levelObj) -> {
            if(!(entityObj instanceof EntityItem) || !(levelObj instanceof WorldServer))return;
            EntityItem item = (EntityItem)entityObj;
            WorldServer world = (WorldServer)levelObj;
            if(!noPickupPlayers.isEmpty() && canPickupSoon(item)){
                for(UUID playerId : noPickupPlayers){
                    EntityPlayerMP player = server==null ? null : server.func_184103_al().func_177451_a(playerId);
                    if(player!=null && Forge113Ops.playerWorld(player)==world && player.func_70068_e(item)<=9.0){
                        item.func_174867_a(20);
                        break;
                    }
                }
            }
            for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
        });
        platform.onBlockBreak((levelObj, playerObj, posObj, stateObj) -> {
            if(!(levelObj instanceof WorldServer) || !(playerObj instanceof EntityPlayerMP))return true;
            WorldServer serverLevel = (WorldServer)levelObj;
            EntityPlayerMP serverPlayer = (EntityPlayerMP)playerObj;
            net.minecraft.util.math.BlockPos pos = (net.minecraft.util.math.BlockPos)posObj;
            IBlockState state = (IBlockState)stateObj;
            for(BreakHook hook : breakHooks){
                if(!hook.allow(serverLevel, serverPlayer, pos))return false;
            }
            if(internalChanges>0)return true;
            Forge113PlayerConnector actor = player(serverPlayer);
            ItemStack previousTool = actor.breakingTool;
            actor.breakingTool = serverPlayer.func_184614_ca().func_77946_l();
            try{
                TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(serverLevel), BlockPos.toPos(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p())));
            }finally{
                actor.breakingTool = previousTool;
            }
            IBlockState after = serverLevel.func_180495_p(pos);
            return after.equals(state);
        });
    }
    private static boolean canPickupSoon(EntityItem item){
        if(PICKUP_DELAY_FIELD==null)return !item.func_174874_s();
        try{return PICKUP_DELAY_FIELD.getInt(item)<=1;}
        catch(IllegalAccessException ex){return !item.func_174874_s();}
    }
    Forge113PlayerConnector player(EntityPlayerMP player){
        return players.compute(Forge113Ops.entityUuid(player), (id, old) -> old==null || old.player!=player ? new Forge113PlayerConnector(player) : old);
    }
    Forge113WorldConnector world(WorldServer level){
        WeakReference<Forge113WorldConnector> ref = worlds.get(level);
        Forge113WorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        Forge113WorldConnector created = new Forge113WorldConnector(level);
        worlds.put(level, new WeakReference<>(created));
        return created;
    }
}
