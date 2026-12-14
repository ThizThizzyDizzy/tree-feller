package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.breaking.PendingBreaks;
import org.spongepowered.api.event.world.UnloadWorldEvent;
import org.spongepowered.api.event.cause.EventContextKeys;
import org.spongepowered.api.item.inventory.ItemStack;
import com.flowpowered.math.vector.Vector3i;
import java.util.HashSet;
import java.util.Set;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.test.TreeFellerTestSequences;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockSnapshot;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockTypes;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.api.event.entity.MoveEntityEvent;
import org.spongepowered.api.event.game.state.GameStoppingServerEvent;
import org.spongepowered.api.event.network.ClientConnectionEvent;
import org.spongepowered.api.world.World;
import com.google.inject.Inject;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.event.player.PlayerBreakBlockEvent;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.spongepowered.api.config.DefaultConfig;
import org.spongepowered.api.data.Transaction;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.Item;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.Order;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.game.state.GameStartedServerEvent;
import org.spongepowered.api.plugin.Plugin;
@Plugin(id=TreeFellerSponge.PLUGIN_ID,name="Tree Feller",version="2.0.0")
public class TreeFellerSponge{
    public static final String PLUGIN_ID="treefeller";
    static TreeFellerSponge instance;
    static int internalChanges;
    final PendingBreaks consumedBreaks=new PendingBreaks();
    final Map<UUID,Set<Long>> internalBlocks=new HashMap<>();
    void recordInternal(World world,int x,int y,int z){
        if(internalBlocks.isEmpty())connector.schedule(1,internalBlocks::clear);
        internalBlocks.computeIfAbsent(world.getUniqueId(),id -> new HashSet<>()).add(BlockPos.toPos(x,y,z));
    }
    final Map<UUID,SpongeFallingBlock> falling=new HashMap<>();
    final Map<UUID,SpongePlayerConnector> players=new HashMap<>();
    final Map<UUID,SpongeWorldConnector> worlds=new HashMap<>();
    public SpongeConnector connector;
    SpongeControls controls;
    @Inject @DefaultConfig(sharedRoot=true) public Path configPath;
    @Listener(order=Order.FIRST) public void onServerStart(GameStartedServerEvent event){
        instance=this;SpongeMaterials.initialize();SpongePermissions.register(this);TreeFellerCore.initialize(connector=new SpongeConnector(this));
        controls=new SpongeControls(this);
        Sponge.getCommandManager().register(this,controls,"treefeller","tf");
        Sponge.getEventManager().registerListeners(this,controls);
        if(Sponge.getPluginManager().getPlugin("mcautotester").isPresent())TreeFellerTestSequences.register(new SpongeTestPlatform(this));
    }
    SpongePlayerConnector player(Player player){return players.compute(player.getUniqueId(),(id,old) -> old==null||old.player!=player?new SpongePlayerConnector(player):old);}
    SpongeWorldConnector world(World world){return worlds.compute(world.getUniqueId(),(id,old) -> old==null||old.world!=world?new SpongeWorldConnector(world):old);}
    @Listener(order=Order.POST) public void onUnload(UnloadWorldEvent event){
        if(event.isCancelled())return;
        World unloaded=event.getTargetWorld();
        worlds.computeIfPresent(unloaded.getUniqueId(),(id,old) -> old.world==unloaded?null:old);
        internalBlocks.remove(unloaded.getUniqueId());
    }
    @Listener public void onQuit(ClientConnectionEvent.Disconnect event){
        controls.forget(event.getTargetEntity().getUniqueId());
        SpongePlayerConnector player=players.remove(event.getTargetEntity().getUniqueId());
        if(player!=null)TreeFellerDebugger.clear(player);
    }
    @Listener public void onTeleport(MoveEntityEvent.Teleport event){
        if(event.getTargetEntity() instanceof Player&&!event.getFromTransform().getExtent().equals(event.getToTransform().getExtent()))
            TreeFellerDebugger.clear(player((Player)event.getTargetEntity()));
    }
    @Listener public void onStop(GameStoppingServerEvent event){
        if(connector!=null)connector.tasks.close();
        RegionWork.close();
        TreeFellerCompatibility.close();
        TreeFellerDebugger.clearAll();
    }
    @Listener(order=Order.POST) public void onBreak(ChangeBlockEvent.Break event){
        if(internalChanges>0||event.isCancelled())return;
        Player player=event.getCause().first(Player.class).orElse(null);if(player==null)return;
        for(Transaction<BlockSnapshot> transaction:event.getTransactions()){
            if(!transaction.isValid())continue;
            transaction.getOriginal().getLocation().ifPresent(location -> {
                long position=BlockPos.toPos(location.getBlockX(),location.getBlockY(),location.getBlockZ());
                Set<Long> internal=internalBlocks.get(location.getExtent().getUniqueId());
                if(internal!=null&&internal.contains(position))return;
                recordInternal(location.getExtent(),location.getBlockX(),location.getBlockY(),location.getBlockZ());
                // Sponge posts block transactions after applying the candidate state.
                // Core scans the pre-break block, as it does for Bukkit's break hook.
                BlockSnapshot current=location.createSnapshot();
                internalChanges++;
                try{
                    SpongeNbt.restore(world(location.getExtent()),position,transaction.getOriginal());
                    SpongePlayerConnector actor=player(player);
                    ItemStack previousTool=actor.breakingTool;
                    actor.breakingTool=event.getCause().getContext().get(EventContextKeys.USED_ITEM).map(snapshot -> snapshot.createStack()).orElse(null);
                    try{TreeFellerEvents.fireEvent(new PlayerBreakBlockEvent(actor,world(location.getExtent()),BlockPos.toPos(location.getBlockX(),location.getBlockY(),location.getBlockZ())));}
                    finally{actor.breakingTool=previousTool;}
                    if(!location.getBlock().equals(transaction.getOriginal().getState())){
                        connector.schedule(1,consumedBreaks.record(player.getUniqueId(),location.getExtent().getUniqueId(),position));
                    }
                }finally{
                    try{if(location.getBlock().equals(transaction.getOriginal().getState()))SpongeNbt.restore(world(location.getExtent()),position,current);}
                    finally{internalChanges--;}
                }
            });
        }
    }
    @Listener(order=Order.POST) public void onBlockTransactions(ChangeBlockEvent.Post event){
        if(internalChanges>0||event.isCancelled()||internalBlocks.isEmpty())return;
        for(Transaction<BlockSnapshot> transaction:event.getTransactions()){
            if(!transaction.isValid()||transaction.getCustom().isPresent())continue;
            BlockSnapshot original=transaction.getOriginal();
            BlockState updated=transaction.getFinal().getState();
            BlockState previous=original.getState();
            if(previous.equals(updated)||!previous.getTrait("check_decay")
                    .flatMap(trait -> previous.withTrait(trait,true)).filter(updated::equals).isPresent())continue;
            original.getLocation().ifPresent(location -> {
                World target=location.getExtent();
                long pos=BlockPos.toPos(location.getBlockX(),location.getBlockY(),location.getBlockZ());
                Set<Long> changed=internalBlocks.get(target.getUniqueId());
                if(changed==null||!changed.contains(pos)||location.getBlockType()!=BlockTypes.AIR)return;
                // Sponge replays the log break's captured decay updates after this event.
                // A decay flag update must not bring back a leaf TreeFeller already removed.
                connector.schedule(1,() -> {
                    if(transaction.isValid()&&!transaction.getCustom().isPresent()
                            &&Sponge.getServer().getWorld(target.getUniqueId()).orElse(null)==target
                            &&target.getChunkAtBlock(location.getBlockPosition()).isPresent()
                            &&location.getBlock().equals(updated))world(target).removeBlock(pos);
                });
            });
        }
    }
    @Listener public void onVanillaDrops(SpawnEntityEvent event){
        if(!event.getCause().first(BlockSnapshot.class).isPresent())return;
        if(internalChanges>0)return;
        Player player=event.getCause().first(Player.class).orElse(null);if(player==null)return;
        UUID playerId=player.getUniqueId();if(!consumedBreaks.hasPending(playerId))return;
        event.filterEntities(entity -> {
            if(!(entity instanceof Item))return true;
            Vector3i p=entity.getLocation().getBlockPosition();
            return !consumedBreaks.contains(playerId,entity.getWorld().getUniqueId(),BlockPos.toPos(p.getX(),p.getY(),p.getZ()));
        });
        if(event.getEntities().isEmpty())event.setCancelled(true);
    }
    @Listener(order=Order.LAST) public void onFalling(ChangeBlockEvent.Place event){
        for(Entity entity:event.getCause().allOf(Entity.class)){
            SpongeFallingBlock handle=falling.get(entity.getUniqueId());if(handle==null)continue;
            if(handle.impactReported){event.setCancelled(true);continue;}
            boolean cancelled=event.isCancelled();event.setCancelled(true);
            for(Transaction<BlockSnapshot> transaction:event.getTransactions()){
                BlockSnapshot snapshot=transaction.getFinal();
                long pos=BlockPos.toPos(snapshot.getPosition().getX(),snapshot.getPosition().getY(),snapshot.getPosition().getZ());
                boolean refused=cancelled||!transaction.isValid();float distance=entity.get(Keys.FALL_DISTANCE).orElse(0f);
                handle.impactReported=true;handle.pendingLanding=true;
                connector.schedule(1,() -> {try{if(refused)handle.failed.accept(pos);else handle.impact.accept(pos,distance);}finally{handle.pendingLanding=false;}});
                break;
            }
        }
    }
}
