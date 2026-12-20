package com.thizthizzydizzy.treefeller.platform.forge.version.v1_12_2;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.lang.reflect.Field;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
final class Forge112Backend{
    interface BreakHook{
        boolean allow(WorldServer world, EntityPlayerMP player, int x, int y, int z);
    }
    interface ItemSpawnHook{
        void onSpawn(WorldServer world, EntityItem entity);
    }
    private static final Field PICKUP_DELAY;
    static{
        Field f = null;
        try{
            f = EntityItem.class.getDeclaredField("field_145804_b");
            f.setAccessible(true);
        }catch(ReflectiveOperationException ignored){}
        PICKUP_DELAY = f;
    }
    static Forge112Backend instance;
    static int internalChanges;
    MinecraftServer server;
    Forge112Connector connector;
    final Forge112Controls controls = new Forge112Controls(this);
    final Map<UUID, Forge112FallingBlock> falling = new HashMap<>();
    final Map<UUID, Forge112PlayerConnector> players = new HashMap<>();
    final Map<WorldServer, WeakReference<Forge112WorldConnector>> worlds = new WeakHashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    Forge112Backend(){
        instance = this;
    }
    void onServerStarting(MinecraftServer srv){
        this.server = srv;
        Forge112Materials.initialize();
        TreeFellerCore.initialize(connector = new Forge112Connector(this));
        if(TreeFellerForge.isModLoaded("mcautotester")){
            TreeFellerTestSequences.register(new Forge112TestPlatform(this));
        }
    }
    void onServerStarted(){
        if(connector!=null)connector.registerDimensions();
    }
    void onServerStopping(MinecraftServer srv){
        boolean hadFalling = !falling.isEmpty();
        List<Forge112FallingBlock> finalized = new ArrayList<>();
        for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
            for(Forge112FallingBlock block : new ArrayList<>(falling.values())){
                finalized.add(block);
                block.finalizeOnUnload();
            }
        }
        if(hadFalling && srv!=null){
            for(Forge112FallingBlock block : finalized){
                int cx = ((int)Math.floor(block.entity.field_70165_t))>>4;
                int cz = ((int)Math.floor(block.entity.field_70161_v))>>4;
                Chunk chunk = block.world.func_72964_e(cx, cz);
                if(chunk!=null)chunk.func_76630_e();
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
        if(!noPickupPlayers.isEmpty() && srv.func_184103_al()!=null){
            for(EntityPlayerMP p : srv.func_184103_al().func_181057_v()){
                if(!noPickupPlayers.contains(p.func_110124_au()))continue;
                for(Object obj : new ArrayList<>(p.field_70170_p.field_72996_f)){
                    if(obj instanceof EntityItem){
                        EntityItem item = (EntityItem)obj;
                        double dx = item.field_70165_t-p.field_70165_t, dy = item.field_70163_u-p.field_70163_u, dz = item.field_70161_v-p.field_70161_v;
                        if(!item.field_70128_L && dx*dx+dy*dy+dz*dz<=9.0 && pickupDelay(item)<=1){
                            item.func_174867_a(20);
                        }
                    }
                }
            }
        }
    }
    private static int pickupDelay(EntityItem item){
        if(PICKUP_DELAY==null)return 0;
        try{return PICKUP_DELAY.getInt(item);}
        catch(IllegalAccessException ex){return 0;}
    }
    void onPlayerLogout(EntityPlayerMP player){
        UUID id = player.func_110124_au();
        ForgePermissions.forget(id);
        controls.forget(id);
        Forge112PlayerConnector removed = players.remove(id);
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
        net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
        IBlockState before = world.func_180495_p(p);
        Forge112PlayerConnector actor = player(player);
        ItemStack previousTool = actor.breakingTool;
        ItemStack held = player.func_184614_ca();
        actor.breakingTool = held.func_190926_b() ? ItemStack.field_190927_a : held.func_77946_l();
        try{
            TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(world), BlockPos.toPos(x, y, z)));
        }finally{
            actor.breakingTool = previousTool;
        }
        return world.func_180495_p(p).equals(before);
    }
    Forge112PlayerConnector player(EntityPlayerMP player){
        return players.compute(player.func_110124_au(), (id, old) -> old==null || old.player!=player ? new Forge112PlayerConnector(player) : old);
    }
    void onWorldUnload(WorldServer world){
        boolean finalized = false;
        for(int pass = 0; pass<16; pass++){
            boolean any = false;
            for(Forge112FallingBlock block : new ArrayList<>(falling.values())){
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
    Forge112WorldConnector world(WorldServer world){
        WeakReference<Forge112WorldConnector> ref = worlds.get(world);
        Forge112WorldConnector existing = ref==null ? null : ref.get();
        if(existing!=null)return existing;
        Forge112WorldConnector created = new Forge112WorldConnector(world);
        worlds.put(world, new WeakReference<>(created));
        return created;
    }
}
