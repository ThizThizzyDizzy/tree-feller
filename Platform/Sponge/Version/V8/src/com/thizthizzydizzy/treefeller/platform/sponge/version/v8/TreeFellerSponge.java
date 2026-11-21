package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.breaking.PendingBreaks;
import org.spongepowered.api.event.world.UnloadWorldEvent;
import org.spongepowered.api.block.BlockSnapshot;
import org.spongepowered.api.event.EventContextKeys;
import org.spongepowered.api.item.inventory.ItemStack;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.command.manager.CommandFailedRegistrationException;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.Item;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.api.event.entity.ChangeEntityWorldEvent;
import org.spongepowered.api.event.lifecycle.RegisterCommandEvent;
import org.spongepowered.api.event.lifecycle.StoppingEngineEvent;
import org.spongepowered.api.event.network.ServerSideConnectionEvent;
import org.spongepowered.api.world.server.ServerWorld;
import org.spongepowered.api.world.server.ServerLocation;
import org.spongepowered.math.vector.Vector3i;
import com.google.inject.Inject;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.spongepowered.api.Server;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.config.DefaultConfig;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.Order;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.block.InteractBlockEvent;
import org.spongepowered.api.event.lifecycle.StartedEngineEvent;
import org.spongepowered.api.block.transaction.BlockTransaction;
import org.spongepowered.api.block.transaction.Operations;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.plugin.PluginContainer;
import org.spongepowered.plugin.builtin.jvm.Plugin;
@Plugin(TreeFellerSponge.PLUGIN_ID)
public class TreeFellerSponge{
    public static final String PLUGIN_ID="treefeller";
    static TreeFellerSponge instance;
    static int internalChanges;
    final PendingBreaks consumedBreaks=new PendingBreaks();
    final Map<UUID,SpongeFallingBlock> falling=new HashMap<>();
    final Map<UUID,SpongePlayerConnector> players=new HashMap<>();
    final Map<UUID,SpongeWorldConnector> worlds=new HashMap<>();
    @Inject PluginContainer container;
    @Inject @DefaultConfig(sharedRoot=true) public Path configPath;
    public SpongeConnector connector;
    final SpongeControls controls=new SpongeControls(this);
    @Listener public void onCommands(RegisterCommandEvent<Command.Raw> event) throws CommandFailedRegistrationException{event.register(container,controls,"treefeller","tf");}
    @Listener(order=Order.FIRST) public void onServerStart(StartedEngineEvent<Server> event){instance=this;SpongeMaterials.initialize();SpongePermissions.register(this);TreeFellerCore.initialize(connector=new SpongeConnector(this));
        Sponge.eventManager().registerListeners(container,controls);
        if(Sponge.pluginManager().plugin("mcautotester").isPresent())TreeFellerTestSequences.register(new SpongeTestPlatform(this));}
    SpongePlayerConnector player(ServerPlayer player){return players.compute(player.uniqueId(),(id,old) -> old==null||old.player!=player?new SpongePlayerConnector(player):old);}
    SpongeWorldConnector world(ServerWorld world){return worlds.compute(world.uniqueId(),(id,old) -> old==null||old.world!=world?new SpongeWorldConnector(world):old);}
    @Listener public void onUnload(UnloadWorldEvent event){
        ServerWorld unloaded=event.world();
        worlds.computeIfPresent(unloaded.uniqueId(),(id,old) -> old.world==unloaded?null:old);
    }
    @Listener public void onQuit(ServerSideConnectionEvent.Disconnect event){
        connector.schedule(1,() -> players.entrySet().removeIf(entry -> {
            if(Sponge.server().player(entry.getKey()).isPresent())return false;
            controls.forget(entry.getKey());TreeFellerDebugger.clear(entry.getValue());return true;
        }));
    }
    @Listener public void onWorldChange(ChangeEntityWorldEvent.Post event){
        if(event.entity() instanceof ServerPlayer)TreeFellerDebugger.clear(player((ServerPlayer)event.entity()));
    }
    @Listener public void onStop(StoppingEngineEvent<Server> event){
        if(connector!=null)connector.tasks.close();
        RegionWork.close();
        TreeFellerCompatibility.close();
        TreeFellerDebugger.clearAll();
    }
    @Listener public void onVanillaDrops(SpawnEntityEvent event){
        // API 14's native drops retain the mining interaction rather than the block transaction.
        // Explicit plugin spawns may share that interaction and must remain untouched.
        if(event.cause().first(PluginContainer.class).isPresent())return;
        if(!event.cause().first(ChangeBlockEvent.class).isPresent()&&!event.cause().first(InteractBlockEvent.Primary.Finish.class).isPresent())return;
        if(internalChanges>0)return;
        ServerPlayer player=event.cause().first(ServerPlayer.class).orElse(null);if(player==null)return;
        UUID playerId=player.uniqueId();if(!consumedBreaks.hasPending(playerId))return;
        event.filterEntities(entity -> {
            if(!(entity instanceof Item))return true;
            ServerLocation location=entity.serverLocation();
            Vector3i p=location.blockPosition();
            return !consumedBreaks.contains(playerId,location.world().uniqueId(),BlockPos.toPos(p.x(),p.y(),p.z()));
        });
        if(event.entities().isEmpty())event.setCancelled(true);
    }

    @Listener(order=Order.LAST) public void onFalling(ChangeBlockEvent.All event){
        for(Entity entity:event.cause().allOf(Entity.class)){
            SpongeFallingBlock handle=falling.get(entity.uniqueId());if(handle==null)continue;
            if(handle.impactReported){event.setCancelled(true);continue;}
            for(BlockTransaction transaction:event.transactions()){
                if(!transaction.operation().equals(Operations.PLACE.get()))continue;
                Vector3i point=transaction.finalReplacement().position();
                long position=BlockPos.toPos(point.x(),point.y(),point.z());
                boolean refused=event.isCancelled()||!transaction.isValid();
                float distance=entity.get(Keys.FALL_DISTANCE).orElse(0d).floatValue();
                event.setCancelled(true);
                handle.impactReported=true;handle.pendingLanding=true;
                connector.schedule(1,() -> {try{if(refused)handle.failed.accept(position);else handle.impact.accept(position,distance);}finally{handle.pendingLanding=false;}});
                break;
            }
        }
    }
    @Listener(order=Order.POST) public void onBreak(ChangeBlockEvent.All event){
        if(internalChanges>0||event.isCancelled())return;
        ServerPlayer player=event.cause().first(ServerPlayer.class).orElse(null);if(player==null)return;
        for(BlockTransaction transaction:event.transactions()){
            if(!transaction.isValid()||!transaction.operation().equals(Operations.BREAK.get()))continue;
            transaction.original().location().ifPresent(location -> {
                BlockSnapshot current=location.createSnapshot();internalChanges++;
                try{SpongeNbt.restore(location,transaction.original());
                    SpongePlayerConnector actor=player(player);
                    ItemStack previousTool=actor.breakingTool;
                    actor.breakingTool=event.cause().context().get(EventContextKeys.USED_ITEM).map(SpongeVersions.inventory::mutable).orElse(null);
                    try{TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor,world(location.world()),BlockPos.toPos(location.blockX(),location.blockY(),location.blockZ())));}
                    finally{actor.breakingTool=previousTool;}
                    if(!location.block().equals(transaction.original().state())){
                        long position=BlockPos.toPos(location.blockX(),location.blockY(),location.blockZ());
                        connector.schedule(1,consumedBreaks.record(player.uniqueId(),location.world().uniqueId(),position));
                    }
                }finally{
                    try{if(location.block().equals(transaction.original().state()))SpongeNbt.restore(location,current);}
                    finally{internalChanges--;}
                }
            });
        }
    }
}
