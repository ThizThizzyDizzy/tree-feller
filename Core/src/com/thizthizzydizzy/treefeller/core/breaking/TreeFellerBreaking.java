package com.thizthizzydizzy.treefeller.core.breaking;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.BreakingConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.ResultConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.breaking.FellBehavior;
import com.thizthizzydizzy.treefeller.core.config.structure.section.breaking.Landing;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import com.thizthizzydizzy.treefeller.core.debug.*;
import com.thizthizzydizzy.treefeller.core.detection.*;
import com.thizthizzydizzy.treefeller.core.result.TreeFellerResult;
import com.thizthizzydizzy.treefeller.core.result.SaplingReplant;
import java.util.*;
import com.thizthizzydizzy.treefeller.core.compatibility.*;
/** Core owns removal, motion plans, placement, and exactly-once deferred outcomes. */
public class TreeFellerBreaking{
    public static BreakingResult breakTree(IWorldConnector world, IPlayerConnector player, DetectionResult detected, List<TreeNode> nodes, IItemConnector tool){
        PreparedBreak prepared=prepare(world,player,detected,nodes,tool);
        return prepared==null?null:prepared.apply(nodes);
    }
    public static PreparedBreak prepare(IWorldConnector world, IPlayerConnector player, DetectionResult detected, List<TreeNode> nodes, IItemConnector tool){
        DebuggerContext context=TreeFellerDebugger.begin("Breaking",player,world);
        context.at(detected.detected.root.pos);
        BreakingConfiguration config=TreeFellerConfiguration.getCombinedBreakingConfiguration(detected.tree,detected.tool);
        context.values("Breaking settings",config);
        context.summary("Preparing "+nodes.size()+" blocks");
        for(Float v : new Float[]{config.fall_direction_yaw,config.directional_fall_velocity,config.vertical_fall_velocity,config.explosive_fall_velocity,config.random_fall_velocity})
            if(v!=null&&!Float.isFinite(v)){context.fail("Non-finite fall configuration");return null;}
        for(FellBehavior b : new FellBehavior[]{config.trunk_behavior,config.leaves_behavior,config.decoration_behavior})
            if(b!=null&&((b.fall_damage_amount!=null&&!Float.isFinite(b.fall_damage_amount))
                    ||(b.fall_damage_maximum!=null&&!Float.isFinite(b.fall_damage_maximum)))){
                context.fail("Non-finite fall damage configuration");return null;
            }
        try{
            return new PreparedBreak(world,player,detected,nodes,tool,config,
                    TreeFellerConfiguration.getCombinedResultConfiguration(detected.tree,detected.tool),context);
        }catch(IllegalArgumentException ex){
            context.fail("Invalid breaking/result configuration: "+ex.getMessage());
            return null;
        }
    }
    public static final class PreparedBreak{
        private final IWorldConnector world;
        private final CompatibilityContext compatibility;
        private final boolean sendEvents;
        private final IPlayerConnector player;
        private final BreakingConfiguration config;
        private final ResultConfiguration resultConfig;
        private final DebuggerContext context;
        private final Map<Long, BlockPlan> plans=new LinkedHashMap<>();
        private final Set<Long> landedBlocks=new HashSet<>();
        private final Set<BlockPlan> naturalFlights=new HashSet<>();
        private final Map<BlockPlan,Long> pendingLandings=new LinkedHashMap<>();
        private final List<BlockPlan> naturalPending=new ArrayList<>();
        private final SaplingReplant replant;
        private final long origin;
        private final long initiatingEvent;
        private final com.thizthizzydizzy.treefeller.core.result.TreeFellerEffects effects;
        private final int lowest;
        private final FallVector direction;
        private final boolean creative;
        private boolean landingCheckScheduled;
        private int remaining;
        private PreparedBreak(IWorldConnector world,IPlayerConnector player,DetectionResult detected,List<TreeNode> nodes,IItemConnector tool,
                BreakingConfiguration config,ResultConfiguration resultConfig,DebuggerContext context){
            this.world=world;this.player=player;this.config=config;this.resultConfig=resultConfig;this.context=context;
            compatibility=new CompatibilityContext(world,player,tool,detected,nodes);
            sendEvents=Boolean.TRUE.equals(TreeFellerConfiguration.getCombinedBukkitConfiguration(detected.tree,detected.tool).send_block_break_events);
            origin=detected.detected.root.pos;
            RegionWork.Job job=RegionWork.current();
            initiatingEvent=job!=null&&job.original!=null?job.origin:origin;
            effects=new com.thizthizzydizzy.treefeller.core.result.TreeFellerEffects(world,player,origin,nodes,tool,resultConfig.effects);
            lowest=nodes.stream().filter(n -> n.type==TreeNodeType.TRUNK).mapToInt(n -> BlockPos.getY(n.pos)).min().orElse(BlockPos.getY(origin));
            remaining=nodes.size();
            creative=player.getGameMode()==PlayerGameMode.CREATIVE;
            Random random=new Random();
            direction=FallPhysics.direction(config,origin,player.position(),random);
            context.values("Fall direction",direction);
            IItemConnector dropTool=tool.copyForDrops(true,true);
            // Capture every source before delayed layers, foliage physics, or conversions alter it.
            for(TreeNode node : nodes){
                FellBehavior behavior=node.type==TreeNodeType.TRUNK?config.trunk_behavior:node.type==TreeNodeType.LEAVES?config.leaves_behavior:config.decoration_behavior;
                if(behavior==null)behavior=new FellBehavior();
                IBlockDefinition conversion=null;
                if(config.block_conversions!=null)for(Map.Entry<IBlockDefinition,IBlockDefinition> entry : config.block_conversions.entrySet())
                    if(world.matches(node.pos,entry.getKey())){conversion=entry.getValue();break;}
                boolean natural=Boolean.TRUE.equals(behavior.natural),entity=Boolean.TRUE.equals(behavior.fall_as_entities);
                Landing landing=behavior.landing==null?(natural||entity?Landing.PLACE:Landing.BREAK):behavior.landing;
                FallVector velocity=natural?FallPhysics.naturalVelocity(node.pos,lowest,direction,FallPhysics.value(config.vertical_fall_velocity))
                        :FallPhysics.velocity(config,node.pos,origin,direction,random);
                if(context.active(DebugLevel.DETAIL))context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.SELECTED,"behavior: natural="+natural+", entity="+entity+", landing="+landing
                        +", conversion="+DebuggerContext.describe(conversion)+", velocity="+DebuggerContext.describe(velocity));
                plans.put(node.pos,new BlockPlan(node,world.snapshot(node.pos),conversion,behavior,natural,entity,landing,velocity,
                        conversion==null?TreeFellerResult.collectDrops(world,player,node,dropTool,resultConfig):Collections.emptyList()));
            }
            List<TreeNode> replantNodes=new ArrayList<>();
            for(BlockPlan plan : plans.values())if(plan.conversion==null)replantNodes.add(plan.node);
            replant=new SaplingReplant(world,player,detected.tree,replantNodes,resultConfig.sapling_replant,compatibility);
            for(BlockPlan plan : plans.values())if(plan.natural||plan.landing==Landing.PLACE)replant.hold(plan.node.pos);
        }
        public void toolEffects(boolean broken){effects.tool(broken);}
        public synchronized BreakingResult apply(List<TreeNode> nodes){
            Map<Long,List<IItemConnector>> immediate=new LinkedHashMap<>();
            // Remove decorations (children before parents), then leaves, then trunk so
            // neighbor physics updates adjacent trees without detaching this tree's own blocks.
            List<TreeNode> removalOrder=new ArrayList<>(nodes.size());
            for(int i=nodes.size()-1;i>=0;i--)if(nodes.get(i).type==TreeNodeType.DECORATION)removalOrder.add(nodes.get(i));
            for(TreeNode node : nodes)if(node.type==TreeNodeType.LEAVES)removalOrder.add(node);
            for(TreeNode node : nodes)if(node.type!=TreeNodeType.DECORATION&&node.type!=TreeNodeType.LEAVES)removalOrder.add(node);
            Map<Long,BlockPlan> removedPlans=new HashMap<>();
            for(TreeNode node : removalOrder){
                BlockPlan plan=plans.remove(node.pos);
                if(plan==null)throw new IllegalStateException("Block processed twice");
                remaining--;
                if(sendEvents&&node.pos!=initiatingEvent&&!world.sendBlockBreakEvent(node.pos,player)){
                    replant.release(node.pos);
                    context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.RETAINED,"Cancelled Bukkit block break event");
                    continue;
                }
                if(!world.isUnchanged(node.pos,plan.data)){
                    replant.release(node.pos);context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.RETAINED,"Block changed during deferred felling");continue;
                }
                boolean removed=plan.conversion!=null||plan.natural||plan.landing==Landing.PLACE;
                double multiplier=1;
                if(removed)TreeFellerCompatibility.removeBlock(compatibility,node.pos);
                else multiplier=TreeFellerCompatibility.breakBlock(compatibility,node.pos);
                if(plan.conversion==null){
                    TreeFellerResult.multiplyDrops(plan.drops,multiplier);
                }
                java.util.Map<PluginCompatibility,Object> previous=plan.conversion==null?null:TreeFellerCompatibility.capture(compatibility,node.pos);
                if(!world.removeBlock(node.pos,plan.data)){
                    replant.release(node.pos);
                    context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.RETAINED,"Block changed during deferred felling");continue;
                }
                removedPlans.put(node.pos,plan);
                if(plan.conversion!=null){
                    // Vanilla completes the initiating break after MONITOR listeners.
                    world.schedule(origin,1,() -> {
                        // NBT-only conversions need the captured source data to merge into.
                        world.setBlock(node.pos,plan.data);
                        world.setBlock(node.pos,plan.conversion);
                        TreeFellerCompatibility.addBlock(compatibility,node.pos,previous);
                        context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.CONVERTED,"Converted "+node.type+" to "+DebuggerContext.describe(plan.conversion));
                    });
                }else context.decision(DebugLevel.DETAIL,node.pos,OverlayMark.REMOVED,"Removed "+node.type);
            }
            List<BlockPlan> selected=new ArrayList<>(removedPlans.size());
            for(TreeNode node : nodes){
                BlockPlan plan=removedPlans.get(node.pos);
                if(plan!=null)selected.add(plan);
            }
            for(BlockPlan plan : selected){
                effects.block(plan.node.pos);
                if(plan.conversion!=null)continue;
                if(plan.entity){
                    int delay=config.fall_delay==null?0:Math.max(0,config.fall_delay);
                    spawn(plan,delay>0);
                    if(delay>0)plan.handle.schedule(delay,() -> {
                        if(!plan.done){plan.held=false;plan.handle.release(plan.velocity);}
                    });
                }else if(plan.natural||plan.landing==Landing.PLACE){naturalPending.add(plan);}
                else if(plan.landing==Landing.INVENTORY)replant.deliver(plan.node.pos,plan.drops,true);
                else{
                    replant.offer(plan.node.pos,plan.drops,Boolean.TRUE.equals(resultConfig.drop_to_inventory));
                    immediate.put(plan.node.pos,plan.drops);
                }
            }
            // Lay out only after all selected sources are removed, including animated layers.
            if(remaining==0){
                List<BlockPlan> settled=new ArrayList<>(naturalPending);
                naturalPending.clear();
                // The original vanilla break finishes after this callback; do not let it
                // delete a block that has already been placed back at the cut position.
                world.schedule(origin,1,() -> {
                    for(BlockPlan plan : settled)settle(plan);
                });
            }
            replant.start();
            context.user("Processed "+nodes.size()+" blocks");
            for(BlockPlan plan : selected)context.mark(DebugLevel.USER,plan.node.pos,plan.conversion==null?OverlayMark.REMOVED:OverlayMark.CONVERTED);
            return new BreakingResult(selected.stream().map(p -> p.node).collect(java.util.stream.Collectors.toList()),immediate);
        }
        private void settle(BlockPlan plan){
            if(world.requiresCoordination()&&RegionWork.current()==null){world.coordinate(player,() -> settle(plan));return;}
            long target=plan.natural?naturalTarget(plan):plan.node.pos;
            finish(plan,target,false,0);
        }
        private boolean tryPlace(BlockPlan plan,long target){
            // Several native impacts can arrive before the coordinator places
            // the first one. Stack those landings as native collisions would.
            final long destination=stackedTarget(target);
            boolean placed=world.call(destination,() -> {
                if(!replaceable(destination))return false;
                place(destination,rotated(plan,destination));return true;
            });
            if(placed)landedBlocks.add(destination);
            return placed;
        }
        private long stackedTarget(long target){
            while(landedBlocks.contains(target)&&BlockPos.getY(target)+1<world.maxHeight())
                target=BlockPos.toPos(BlockPos.getX(target),BlockPos.getY(target)+1,BlockPos.getZ(target));
            return target;
        }
        private void place(long pos,BlockSnapshot data){
            Map<PluginCompatibility,Object> previous=TreeFellerCompatibility.capture(compatibility,pos);
            world.setBlock(pos,data);
            TreeFellerCompatibility.addBlock(compatibility,pos,previous);
        }
        private boolean replaceable(long pos){
            if(BlockPos.getY(pos)<world.minHeight()||BlockPos.getY(pos)>=world.maxHeight())return false;
            if(world.isAir(pos))return true;
            if(resultConfig.overrideable_blocks!=null)for(IBlockDefinition block : resultConfig.overrideable_blocks)
                if(world.matches(pos,block))return true;
            return false;
        }
        private long naturalTarget(BlockPlan plan){
            long target=plan.node.pos;
            double height=Math.max(0,BlockPos.getY(target)-lowest);
            // V1's horizontal ray stops at a non-overridable obstacle, then settles downward.
            for(double distance=.1;distance<=height+.00001;distance+=.1){
                long candidate=BlockPos.toPos((int)Math.floor(BlockPos.getX(plan.node.pos)+.5+direction.x*distance),BlockPos.getY(plan.node.pos),
                        (int)Math.floor(BlockPos.getZ(plan.node.pos)+.5+direction.z*distance));
                if(!replaceable(candidate)){context.decision(DebugLevel.DETAIL,candidate,OverlayMark.REJECTED,"Natural fall stopped at obstacle");break;}
                target=candidate;
            }
            while(BlockPos.getY(target)>world.minHeight()){
                long below=BlockPos.toPos(BlockPos.getX(target),BlockPos.getY(target)-1,BlockPos.getZ(target));
                if(!replaceable(below))break;
                target=below;
            }
            return target;
        }
        private BlockSnapshot rotated(BlockPlan plan,long target){
            BlockAxis axis=plan.data.axis();
            if(axis==null||!Boolean.TRUE.equals(resultConfig.rotate_logs))return plan.data;
            double dx=Math.abs(BlockPos.getX(target)-BlockPos.getX(origin)),dy=Math.abs(BlockPos.getY(target)-BlockPos.getY(origin)),dz=Math.abs(BlockPos.getZ(target)-BlockPos.getZ(origin));
            if(dx==0&&dy==0&&dz==0)return plan.data;
            // Preserve v1's pillar-axis transformation without platform axis types in Core.
            if(dx>=dy&&dx>dz){if(axis==BlockAxis.Y)axis=BlockAxis.X;else if(axis==BlockAxis.X)axis=BlockAxis.Y;}
            else if(dz>=dy&&dz>=dx){if(axis==BlockAxis.Y)axis=BlockAxis.Z;else if(axis==BlockAxis.Z)axis=BlockAxis.X;}
            return plan.data.withAxis(axis);
        }
        private void spawn(BlockPlan plan,boolean held){
            context.decision(DebugLevel.DETAIL,plan.node.pos,OverlayMark.CANDIDATE,"Spawn falling block, held="+held+", velocity="+DebuggerContext.describe(plan.velocity));
            plan.peak=BlockPos.getY(plan.node.pos)+.5;
            plan.handle=world.spawnFallingBlock(plan.node.pos,plan.data,held?new FallVector(0,0,0):plan.velocity,
                    (target,fallDistance) -> impact(plan,target,fallDistance),target -> finish(plan,target,true,0));
            if(held){
                plan.held=true;
                plan.handle.hold(new FallVector(BlockPos.getX(plan.node.pos)+.5,BlockPos.getY(plan.node.pos),BlockPos.getZ(plan.node.pos)+.5));
            }
            if(plan.natural&&plan.landing==Landing.PLACE&&!creative)naturalFlights.add(plan);
            watch(plan,0);
        }
        private void impact(BlockPlan plan,long target,float fallDistance){
            long below=BlockPos.toPos(BlockPos.getX(target),BlockPos.getY(target)-1,BlockPos.getZ(target));
            if(BlockPos.getY(target)>world.minHeight()&&world.isPassable(below)){
                double downward=Math.min(-.1,plan.handle.velocity().y);
                plan.handle.remove();
                plan.handle=world.spawnFallingBlock(below,plan.data,new FallVector(0,downward,0),
                        (p,d) -> impact(plan,p,d),p -> finish(plan,p,true,0));
                naturalFlights.remove(plan);
                watch(plan,0);
            }else finish(plan,target,false,Math.max(fallDistance,(float)(plan.peak-BlockPos.getY(target))));
        }
        private void watch(BlockPlan plan,int ticks){
            FallingBlockHandle watched=plan.handle;
            FallVector last=watched.position();
            plan.flightPosition=last;
            watched.schedule(1,() -> {
                if(plan.done||plan.handle!=watched)return;
                FallVector p=plan.handle.position();
                plan.peak=Math.max(plan.peak,p.y);
                if(context.enabled(DebugLevel.TRACE))context.trace("Falling "+DebuggerContext.position(plan.node.pos)+": tick="+ticks+", position="+DebuggerContext.describe(p)+", velocity="+DebuggerContext.describe(plan.handle.velocity()));
                context.mark(DebugLevel.TRACE,BlockPos.toPos((int)Math.floor(p.x),(int)Math.floor(p.y),(int)Math.floor(p.z)),OverlayMark.CANDIDATE);
                if(!plan.handle.alive()||(!plan.held&&ticks>=1200)||p.y<world.minHeight()){
                    long target=BlockPos.toPos((int)Math.floor(p.x),Math.max(world.minHeight(),(int)Math.floor(p.y)),(int)Math.floor(p.z));
                    finish(plan,target,true,0);
                }else{
                    if(plan.held)plan.handle.keepAlive();
                    watch(plan,plan.held?0:ticks+1);
                }
            },() -> {
                if(plan.done||plan.handle!=watched)return;
                // An impact may already be queued on the coordinator when its
                // native entity scheduler reports retirement.
                if(watched.alive())return;
                long target=BlockPos.toPos((int)Math.floor(last.x),Math.max(world.minHeight(),(int)Math.floor(last.y)),(int)Math.floor(last.z));
                finish(plan,target,true,0);
            });
        }
        private boolean blocksNaturalFlight(long target){
            // Placing into another log's path can make vanilla stop or discard it early.
            // A falling block is just under one block wide. Check the path of its
            // center against the destination expanded by half that width.
            double x=BlockPos.getX(target),z=BlockPos.getZ(target);
            for(BlockPlan flight : naturalFlights){
                FallVector p=flight.flightPosition,v=flight.velocity;
                if(v.x==0&&v.z==0)continue;
                double enter=0,exit=Double.POSITIVE_INFINITY;
                if(v.x==0){
                    if(p.x<=x-.5||p.x>=x+1.5)continue;
                }else{
                    double a=(x-.5-p.x)/v.x,b=(x+1.5-p.x)/v.x;
                    enter=Math.max(enter,Math.min(a,b));
                    exit=Math.min(exit,Math.max(a,b));
                }
                if(v.z==0){
                    if(p.z<=z-.5||p.z>=z+1.5)continue;
                }else{
                    double a=(z-.5-p.z)/v.z,b=(z+1.5-p.z)/v.z;
                    enter=Math.max(enter,Math.min(a,b));
                    exit=Math.min(exit,Math.max(a,b));
                }
                if(enter<exit)return true;
            }
            return false;
        }
        private synchronized void settleLandings(){
            Set<Long> blockedColumns=new HashSet<>();
            for(Iterator<Map.Entry<BlockPlan,Long>> iterator=pendingLandings.entrySet().iterator();iterator.hasNext();){
                Map.Entry<BlockPlan,Long> entry=iterator.next();
                BlockPlan plan=entry.getKey();
                long target=entry.getValue();
                long destination=stackedTarget(target);
                long column=BlockPos.toPos(BlockPos.getX(target),0,BlockPos.getZ(target));
                if(blockedColumns.contains(column)||blocksNaturalFlight(destination)){
                    blockedColumns.add(column);
                    continue;
                }
                if(!plan.landingFrameComplete&&(plan.landingVisual!=null||world.call(destination,() -> replaceable(destination)))){
                    blockedColumns.add(column);
                    if(plan.landingVisual==null)showLanding(plan,destination);
                    continue;
                }
                iterator.remove();
                try{land(plan,target,false);}
                finally{
                    replant.release(plan.node.pos);
                    if(plan.landingVisual!=null)plan.landingVisual.remove();
                }
            }
            if(!pendingLandings.isEmpty()&&!landingCheckScheduled){
                landingCheckScheduled=true;
                world.schedule(origin,1,() -> {landingCheckScheduled=false;settleLandings();});
            }
        }
        private void showLanding(BlockPlan plan,long destination){
            // Give the client a short final descent before swapping the visual for the block.
            plan.landingVisual=world.spawnFallingBlock(destination,BlockPos.getY(destination)+.25,
                    rotated(plan,destination),new FallVector(0,-.08,0),(p,d) -> {},p -> {});
            world.schedule(destination,2,() -> {
                plan.landingFrameComplete=true;
                settleLandings();
            });
        }
        private synchronized void finish(BlockPlan plan,long target,boolean failed,float distance){
            if(plan.done)return;
            plan.done=true;
            naturalFlights.remove(plan);
            context.decision(DebugLevel.DETAIL,target,OverlayMark.LANDING,"Landing from "+DebuggerContext.position(plan.node.pos)+", failed="+failed+", distance="+distance+", mode="+plan.landing);
            boolean holdThroughPlacement=!failed&&!creative&&plan.natural&&plan.entity&&plan.landing==Landing.PLACE;
            if(!holdThroughPlacement)replant.release(plan.node.pos);
            if(plan.handle!=null){
                float amount=Math.max(0,FallPhysics.value(plan.behavior.fall_damage_amount));
                float maximum=plan.behavior.fall_damage_maximum==null?40:Math.max(0,plan.behavior.fall_damage_maximum);
                float damage=Math.min(maximum,(float)Math.max(0,Math.ceil(distance-1))*amount);
                if(!failed&&damage>0){context.info("Fall damage="+damage+", maximum="+maximum);plan.handle.damageOverlappingEntities(damage);}
            }
            if(plan.entity&&creative){
                if(plan.handle!=null)plan.handle.remove();
                return; // V1's entity falls disappear in creative mode.
            }
            if(holdThroughPlacement){
                plan.handle.remove();
                pendingLandings.put(plan,target);
                settleLandings();
            }else{
                land(plan,target,failed);
                if(plan.handle!=null)plan.handle.remove();
                if(!pendingLandings.isEmpty())settleLandings();
            }
        }
        private void land(BlockPlan plan,long target,boolean failed){
            if(!failed&&plan.landing==Landing.PLACE&&tryPlace(plan,target)){
                context.decision(DebugLevel.USER,target,OverlayMark.LANDING,"Landed "+plan.node.type);
            }else{
                boolean inventory=plan.landing==Landing.INVENTORY||Boolean.TRUE.equals(resultConfig.drop_to_inventory);
                replant.deliver(target,plan.drops,inventory);
                context.decision(DebugLevel.USER,target,OverlayMark.DROP,"Delivered landing drops for "+plan.node.type+"; inventory="+inventory+", stacks="+plan.drops.size());
            }
        }
    }
    private static final class BlockPlan{
        final TreeNode node;
        final BlockSnapshot data;
        final IBlockDefinition conversion;
        final FellBehavior behavior;
        final boolean natural,entity;
        final Landing landing;
        final FallVector velocity;
        final List<IItemConnector> drops;
        volatile FallingBlockHandle handle;
        FallingBlockHandle landingVisual;
        boolean landingFrameComplete;
        FallVector flightPosition;
        double peak;
        volatile boolean done,held;
        BlockPlan(TreeNode node,BlockSnapshot data,IBlockDefinition conversion,FellBehavior behavior,boolean natural,boolean entity,Landing landing,FallVector velocity,List<IItemConnector> drops){
            this.node=node;this.data=data;this.conversion=conversion;this.behavior=behavior;this.natural=natural;this.entity=entity;this.landing=landing;this.velocity=velocity;this.drops=drops;
        }
    }
}
