package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
final class Forge18Backend{
    interface BreakHook{
        boolean allow(WorldServer world, EntityPlayerMP player, int x, int y, int z);
    }
    interface ItemSpawnHook{
        void onSpawn(WorldServer world, EntityItem entity);
    }
    private static final Field PLAYER_LIST_FIELD = playerListField();
    private static Field playerListField(){
        try{
            Field f = ServerConfigurationManager.class.getDeclaredField("field_72404_b");
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    static List<?> onlinePlayers(MinecraftServer srv){
        if(srv==null || srv.func_71203_ab()==null)return Collections.emptyList();
        try{
            List<?> list = (List<?>)PLAYER_LIST_FIELD.get(srv.func_71203_ab());
            return list==null ? Collections.emptyList() : list;
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
    }
    static Forge18Backend instance;
    static int internalChanges;
    MinecraftServer server;
    Forge18Connector connector;
    final Forge18Controls controls = new Forge18Controls(this);
    final Map<UUID, Forge18FallingBlock> falling = new HashMap<>();
    final Map<UUID, Forge18PlayerConnector> players = new HashMap<>();
    final Map<WorldServer, WeakReference<Forge18WorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    Forge18Backend(){
        instance = this;
    }
    void onServerStarting(MinecraftServer srv){
        this.server = srv;
        Forge18Materials.initialize();
        TreeFellerCore.initialize(connector = new Forge18Connector(this));
        if(TreeFellerForge.isModLoaded("mcautotester")){
            TreeFellerTestSequences.register(new Forge18TestPlatform(this));
        }
    }
    void onServerStarted(){
        if(connector!=null)connector.registerDimensions();
    }
    void onServerStopping(MinecraftServer srv){
        boolean hadFalling = !falling.isEmpty();
        List<Forge18FallingBlock> finalized = new ArrayList<>();
        for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
            for(Forge18FallingBlock block : new ArrayList<>(falling.values())){
                finalized.add(block);
                block.finalizeOnUnload();
            }
        }
        if(hadFalling && srv!=null){
            for(Forge18FallingBlock block : finalized){
                int cx = ((int)Math.floor(block.entity.field_70165_t))>>4;
                int cz = ((int)Math.floor(block.entity.field_70161_v))>>4;
                Chunk chunk = block.world.func_72964_e(cx, cz);
                if(chunk!=null)chunk.func_76630_e();
            }
            if(srv.func_71203_ab()!=null)srv.func_71203_ab().func_72389_g();
            if(srv.field_71305_c!=null){
                for(WorldServer w : srv.field_71305_c){
                    if(w!=null){
                        try{w.func_73044_a(true, null); w.func_73041_k();}
                        catch(Exception ex){
                            if(connector!=null)connector.log("Failed to save Forge 1.7.10 dimension "+w.field_73011_w.func_177502_q()+" during shutdown: "+ex);
                        }
                    }
                }
            }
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
    }
    void onServerTick(MinecraftServer srv){
        if(connector!=null)connector.tasks.tick();
        if(!noPickupPlayers.isEmpty() && srv.func_71203_ab()!=null){
            for(Object pObj : onlinePlayers(srv)){
                if(!(pObj instanceof EntityPlayerMP))continue;
                EntityPlayerMP p = (EntityPlayerMP)pObj;
                if(!noPickupPlayers.contains(p.func_110124_au()))continue;
                for(Object obj : new ArrayList<>(p.field_70170_p.field_72996_f)){
                    if(obj instanceof EntityItem){
                        EntityItem item = (EntityItem)obj;
                        double dx = item.field_70165_t-p.field_70165_t, dy = item.field_70163_u-p.field_70163_u, dz = item.field_70161_v-p.field_70161_v;
                        if(!item.field_70128_L && dx*dx+dy*dy+dz*dz<=9.0)item.func_174867_a(20);
                    }
                }
            }
        }
    }
    void onPlayerLogout(EntityPlayerMP player){
        UUID id = player.func_110124_au();
        ForgePermissions.forget(id);
        controls.forget(id);
        Forge18PlayerConnector removed = players.remove(id);
        if(removed!=null)TreeFellerDebugger.clear(removed);
    }
    void onItemSpawn(WorldServer world, EntityItem item){
        for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
    }
    boolean onBlockBreak(WorldServer world, EntityPlayerMP player, int x, int y, int z){
        for(BreakHook hook : breakHooks){
            if(!hook.allow(world, player, x, y, z))return false;
        }
        if(internalChanges>0)return true;
        Block beforeBlock = world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)).func_177230_c();
        int beforeMeta = world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)).func_177230_c().func_176201_c(world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)));
        Forge18PlayerConnector actor = player(player);
        ItemStack previousTool = actor.breakingTool;
        ItemStack held = player.field_71071_by.func_70448_g();
        actor.breakingTool = held==null ? null : held.func_77946_l();
        try{
            TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(world), BlockPos.toPos(x, y, z)));
        }finally{
            actor.breakingTool = previousTool;
        }
        return world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)).func_177230_c()==beforeBlock && world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)).func_177230_c().func_176201_c(world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z)))==beforeMeta;
    }
    Forge18PlayerConnector player(EntityPlayerMP player){
        return players.compute(player.func_110124_au(), (id, old) -> old==null || old.player!=player ? new Forge18PlayerConnector(player) : old);
    }
    void onWorldUnload(WorldServer world){
        boolean finalized = false;
        for(int pass = 0; pass<16; pass++){
            boolean any = false;
            for(Forge18FallingBlock block : new ArrayList<>(falling.values())){
                if(block.world==world){
                    block.finalizeOnUnload();
                    any = true;
                    finalized = true;
                }
            }
            if(!any)break;
        }
        falling.values().removeIf(block -> block.world==world);
        if(finalized){
            try{world.func_73044_a(true, null);}
            catch(Exception ignored){}
        }
        worlds.remove(world);
    }
    Forge18WorldConnector world(WorldServer world){
        WeakReference<Forge18WorldConnector> ref = worlds.get(world);
        Forge18WorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        Forge18WorldConnector created = new Forge18WorldConnector(world);
        worlds.put(world, new WeakReference<>(created));
        return created;
    }
}
