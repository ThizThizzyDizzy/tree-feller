package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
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
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.legacyfabric.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.legacyfabric.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.legacyfabric.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.legacyfabric.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.legacyfabric.fabric.api.registry.CommandRegistrationCallback;
import net.minecraft.class_1071;
import net.minecraft.class_1101;
import net.minecraft.class_1150;
import net.minecraft.class_1196;
import net.minecraft.class_197;
import net.minecraft.class_2053;
import net.minecraft.class_795;
import net.minecraft.class_798;
import net.minecraft.class_799;
import net.minecraft.class_964;
import net.minecraft.server.MinecraftServer;
public class FabricBackendV1_7_10 implements FabricBackend{
    interface BreakHook{
        boolean allow(class_795 world, class_798 player, int x, int y, int z);
    }
    interface ItemSpawnHook{
        void onSpawn(class_795 world, class_964 entity);
    }
    private static final Field INTERACTION_MANAGER_FIELD;
    static{
        try{
            INTERACTION_MANAGER_FIELD = class_798.class.getField("field_2825");
            INTERACTION_MANAGER_FIELD.setAccessible(true);
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(INTERACTION_MANAGER_FIELD, INTERACTION_MANAGER_FIELD.getModifiers() & ~Modifier.FINAL);
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    static FabricBackendV1_7_10 instance;
    static int internalChanges;
    MinecraftServer server;
    FabricConnectorV1_7_10 connector;
    final FabricControlsV1_7_10 controls = new FabricControlsV1_7_10(this);
    final Map<UUID, FabricFallingBlockV1_7_10> falling = new HashMap<>();
    final Map<UUID, FabricPlayerConnectorV1_7_10> players = new HashMap<>();
    final Map<class_795, FabricWorldConnectorV1_7_10> worlds = new HashMap<>();
    final List<BreakHook> breakHooks = new CopyOnWriteArrayList<>();
    final List<ItemSpawnHook> itemSpawnHooks = new CopyOnWriteArrayList<>();
    final Set<UUID> noPickupPlayers = ConcurrentHashMap.newKeySet();
    @Override public void initialize(){
        instance = this;
        CommandRegistrationCallback.EVENT.register(registry -> registry.register(controls.command()));
        ServerLifecycleEvents.SERVER_STARTING.register(srv -> {
            this.server = srv;
            FabricMaterialsV1_7_10.initialize();
            TreeFellerCore.initialize(connector = new FabricConnectorV1_7_10(this));
            if(TreeFellerFabric.isModLoaded("mcautotester")){
                TreeFellerTestSequences.register(new FabricTestPlatformV1_7_10(this));
            }
        });
        ServerLifecycleEvents.SERVER_STARTED.register(srv -> {
            if(connector!=null)connector.registerDimensions();
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> {
            boolean hadFalling = !falling.isEmpty();
            List<FabricFallingBlockV1_7_10> finalized = new ArrayList<>();
            for(int pass = 0; pass<16 && !falling.isEmpty(); pass++){
                for(FabricFallingBlockV1_7_10 block : new ArrayList<>(falling.values())){
                    finalized.add(block);
                    block.finalizeOnUnload();
                }
            }
            if(hadFalling && srv!=null){
                for(FabricFallingBlockV1_7_10 block : finalized){
                    int cx = ((int)Math.floor(block.entity.field_3252))>>4;
                    int cz = ((int)Math.floor(block.entity.field_3254))>>4;
                    class_1196 chunk = block.world.method_3688(cx, cz);
                    if(chunk!=null)chunk.method_3910();
                }
                if(srv.method_3004()!=null)srv.method_3004().method_2011();
                if(srv.field_3850!=null){
                    for(class_795 w : srv.field_3850){
                        if(w!=null){
                            try{w.method_8133(true, null); w.method_2145();}
                            catch(Exception ex){
                                if(connector!=null)connector.log("Failed to save Legacy Fabric dimension "+w.field_4558.field_4791+" during shutdown: "+ex);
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
        });
        ServerTickEvents.END_SERVER_TICK.register(srv -> {
            if(connector!=null)connector.tasks.tick();
            if(srv.method_3004()!=null){
                for(Object obj : srv.method_3004().field_2708){
                    if(obj instanceof class_798)ensureInteractionHook((class_798)obj);
                }
            }
            if(!noPickupPlayers.isEmpty() && srv.method_3004()!=null){
                for(Object pObj : srv.method_3004().field_2708){
                    if(!(pObj instanceof class_798))continue;
                    class_798 p = (class_798)pObj;
                    if(!noPickupPlayers.contains(p.method_6099()))continue;
                    for(Object obj : new ArrayList<>(p.field_3248.field_4541)){
                        if(obj instanceof class_964){
                            class_964 item = (class_964)obj;
                            double dx = item.field_3252-p.field_3252, dy = item.field_3253-p.field_3253, dz = item.field_3254-p.field_3254;
                            if(!item.field_3204 && item.field_3894<=1 && dx*dx+dy*dy+dz*dz<=9.0)item.field_3894 = 20;
                        }
                    }
                }
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) -> {
            class_798 player = handler.field_8928;
            Channel ch = FabricTestOutputRecorderV1_7_10.channelOf(player);
            if(ch!=null && ch.pipeline().get("packet_handler")!=null && ch.pipeline().get("treefeller_chat_input")==null){
                ch.pipeline().addBefore("packet_handler", "treefeller_chat_input", new ChannelInboundHandlerAdapter(){
                    @Override public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception{
                        if(msg instanceof class_2053){
                            String text = ((class_2053)msg).method_7953();
                            if(text!=null && !text.startsWith("/") && !controls.onChat(player, text))return;
                        }
                        super.channelRead(ctx, msg);
                    }
                });
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, srv) -> {
            UUID id = handler.field_8928.method_6099();
            FabricPermissions.forget(id);
            controls.forget(id);
            FabricPlayerConnectorV1_7_10 removed = players.remove(id);
            if(removed!=null)TreeFellerDebugger.clear(removed);
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if(entity instanceof class_964){
                class_964 item = (class_964)entity;
                for(ItemSpawnHook hook : itemSpawnHooks)hook.onSpawn(world, item);
            }
        });
    }
    private void ensureInteractionHook(class_798 player){
        if(player.field_2825 instanceof TreeFellerInteractionManager)return;
        class_799 old = player.field_2825;
        TreeFellerInteractionManager wrapped = new TreeFellerInteractionManager(old.field_2844, player);
        wrapped.method_2171(old.method_2172());
        try{INTERACTION_MANAGER_FIELD.set(player, wrapped);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    FabricPlayerConnectorV1_7_10 player(class_798 player){
        return players.compute(player.method_6099(), (id, old) -> old==null || old.player!=player ? new FabricPlayerConnectorV1_7_10(player) : old);
    }
    FabricWorldConnectorV1_7_10 world(class_795 world){
        return worlds.computeIfAbsent(world, FabricWorldConnectorV1_7_10::new);
    }
    private final class TreeFellerInteractionManager extends class_799{
        TreeFellerInteractionManager(class_1150 world, class_798 player){
            super(world);
            this.field_2845 = player;
        }
        @Override public boolean method_2173(int x, int y, int z){
            if(!(this.field_2844 instanceof class_795) || this.field_2845==null)return super.method_2173(x, y, z);
            class_795 world = (class_795)this.field_2844;
            class_798 player = this.field_2845;
            if(this.method_2172().method_3768() && !player.method_4579(x, y, z))return false;
            if(this.method_2172().method_3769() && player.method_2640()!=null && player.method_2640().method_3421() instanceof class_1101)return false;
            for(BreakHook hook : breakHooks){
                if(!hook.allow(world, player, x, y, z))return false;
            }
            if(internalChanges>0)return super.method_2173(x, y, z);
            class_197 beforeBlock = world.method_3774(x, y, z);
            int beforeMeta = world.method_3777(x, y, z);
            FabricPlayerConnectorV1_7_10 actor = player(player);
            class_1071 previousTool = actor.breakingTool;
            class_1071 held = player.field_3999.method_3142();
            actor.breakingTool = held==null ? null : held.method_3442();
            try{
                TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor, world(world), BlockPos.toPos(x, y, z)));
            }finally{
                actor.breakingTool = previousTool;
            }
            if(world.method_3774(x, y, z)!=beforeBlock || world.method_3777(x, y, z)!=beforeMeta){
                return false;
            }
            return super.method_2173(x, y, z);
        }
    }
}
