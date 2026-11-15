package com.thizthizzydizzy.treefeller.core.result;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.config.structure.*;
import com.thizthizzydizzy.treefeller.core.config.structure.section.DetectionConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import com.thizthizzydizzy.treefeller.core.cutting.TreeFellerCutting;
import com.thizthizzydizzy.treefeller.core.detection.*;
import com.thizthizzydizzy.treefeller.core.trigger.TreeFellerTrigger;
import com.thizthizzydizzy.treefeller.core.debug.*;
import java.util.*;
/** Server-thread cascade work. No platform state or mutable global "cascading" flag. */
public final class TreeFellerCascade{
    private static final int[][] DIRECT = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    private static final Map<IPlayerConnector,Queue> queues=new ConcurrentHashMap<>();
    private static final class Queue{
        final ConcurrentLinkedDeque<Search> pending=new ConcurrentLinkedDeque<>();
        final AtomicBoolean scheduled=new AtomicBoolean();
    }
    private static final Map<TreeFellerConfiguration, Integer> active = new ConcurrentHashMap<>();
    private TreeFellerCascade(){}
    public static boolean busy(IPlayerConnector player){
        Queue queue=queues.get(player);
        return queue!=null&&(queue.scheduled.get()||!queue.pending.isEmpty());
    }
    public static final class Chain{
        final Set<Long> claimed = new HashSet<>();
    }
    /** Capture external leaf boundaries before the selected blocks disappear. */
    public static Runnable enqueue(IWorldConnector world, IPlayerConnector player, DetectionResult detected,
            List<TreeNode> nodes, Collection<Long> sourceTrunks, Chain chain){
        DebuggerContext context=TreeFellerDebugger.begin(DebugPhase.CASCADE,player,world);
        context.values("Cascade settings",TreeFellerConfiguration.getCombinedResultConfiguration(detected.tree,detected.tool).cascade);
        if(chain==null)chain = new Chain();
        chain.claimed.addAll(sourceTrunks);
        for(TreeNode node : nodes)chain.claimed.add(node.pos);
        boolean enabled = Boolean.TRUE.equals(TreeFellerConfiguration.getCombinedResultConfiguration(detected.tree, detected.tool).cascade.enable);
        TreeFellerConfiguration owner = TreeFellerCore.config;
        active.merge(owner, 1, Integer::sum);
        Runnable complete = new Runnable(){
            private final AtomicBoolean done=new AtomicBoolean();
            @Override public void run(){
                if(!done.compareAndSet(false,true))return;
                active.computeIfPresent(owner,(key,count) -> count<=1?null:count-1);
            }
        };
        if(!enabled){context.summary("Cascade disabled");return complete;}
        context.user("Searching for connected trees");
        context.mark(DebugLevel.USER,detected.detected.root.pos,OverlayMark.CASCADE);
        List<TreeConfiguration> targets = new ArrayList<>();
        if(detected.tree.cascade_trees==null)targets.add(detected.tree);
        else for(int index : detected.tree.cascade_trees){
            if(index>=0&&index<TreeFellerCore.config.trees.length&&!targets.contains(TreeFellerCore.config.trees[index]))
                targets.add(TreeFellerCore.config.trees[index]);
        }
        if(targets.isEmpty()){context.summary("No cascade target species");return complete;}
        Set<Long> boundaries = new LinkedHashSet<>();
        for(TreeNode node : nodes)for(int[] dir : DIRECT){
            long pos = BlockPos.getRelative(node.pos, dir[0], dir[1], dir[2]);
            if(!chain.claimed.contains(pos))boundaries.add(pos);
        }
        Queue queue=queues.computeIfAbsent(player,k -> new Queue());
        try(RegionWork.ReadView ignored=RegionWork.readView()){
        for(long pos : boundaries){
            // Foreign boundaries are inspected asynchronously rather than silently truncating the chain.
            if(!world.canAccess(pos)||targets.stream().anyMatch(tree -> matches(world,pos,tree.leaves))){
                queue.pending.add(new Search(world,player,targets,pos,chain));
                context.decision(DebugLevel.DETAIL,pos,OverlayMark.CASCADE,"Queued external leaf boundary");
            }else context.trace("No cascade leaves at "+DebuggerContext.position(pos));
        }
        }
        schedule(queue);
        return complete;
    }
    private static void schedule(Queue queue){
        if(queue.pending.isEmpty()||!queue.scheduled.compareAndSet(false,true))return;
        Search first=queue.pending.peek();
        first.world.schedule(first.start,1,() -> tick(queue));
    }
    private static void tick(Queue queue){
        boolean handedOff=false;
        try{
            ConcurrentLinkedDeque<Search> pending=queue.pending;
            int checks=0,felled=0;
            int checkLimit=Math.max(1,TreeFellerCore.config.global.result.cascade.cascade_check_limit);
            int fellLimit=Math.max(1,TreeFellerCore.config.global.result.cascade.parallel_cascade_limit);
            while(!pending.isEmpty()&&checks<checkLimit&&felled<fellLimit&&active.getOrDefault(TreeFellerCore.config,0)<fellLimit){
                Search search=pending.peek();
                if(search.config!=TreeFellerCore.config){pending.remove();continue;}
                if(!search.world.canAccess(search.start))break;
                if(!search.player.canAccess()){
                    handedOff=true;search.world.coordinate(search.player,() -> tick(queue));return;
                }
                long pos;
                DetectionResult detected;
                try(RegionWork.AccessCheck access=RegionWork.checkAccess()){
                    if(search.candidates==null){search.scan();checks++;}
                    if(access.incomplete()){
                        handedOff=true;handoff(queue,search);return;
                    }
                    if(search.candidates.isEmpty()){pending.remove();continue;}
                    search.context.summary("Cascade budgets: checks="+checks+"/"+checkLimit+", felled="+felled+"/"+fellLimit+", active="+active.getOrDefault(TreeFellerCore.config,0));
                    pos=search.candidates.peek();
                    if(search.chain.claimed.contains(pos)){search.candidates.remove();continue;}
                    detected=TreeFellerTrigger.detect(search.player,search.world,pos,false,search.targets,true);
                    if(access.incomplete()){
                        handedOff=true;handoff(queue,search);return;
                    }
                }
                boolean cut=detected!=null&&TreeFellerCutting.cut(search.world,search.player,detected,search.chain);
                if(!cut&&RegionWork.current()!=null&&RegionWork.current().retryPlanning)break;
                search.candidates.remove();
                if(cut){
                    felled++;search.context.decision(DebugLevel.USER,pos,OverlayMark.CASCADE,"Felled connected tree");
                }else search.context.decision(DebugLevel.DETAIL,pos,OverlayMark.REJECTED,"Cascade tree detection or cutting refused");
            }
        }finally{
            if(!handedOff){queue.scheduled.set(false);schedule(queue);}
        }
    }
    private static void handoff(Queue queue,Search search){
        search.candidates=null;
        search.world.coordinate(search.player,() -> tick(queue));
    }
    private static boolean matches(IWorldConnector world, long pos, IBlockDefinition[] blocks){
        if(blocks!=null)for(IBlockDefinition block : blocks)if(world.matches(pos, block))return true;
        return false;
    }
    private static final class Search{
        final DebuggerContext context;
        final IWorldConnector world;
        final IPlayerConnector player;
        final TreeFellerConfiguration config = TreeFellerCore.config;
        final List<TreeConfiguration> targets;
        final long start;
        final Chain chain;
        ArrayDeque<Long> candidates;
        Search(IWorldConnector world, IPlayerConnector player, List<TreeConfiguration> targets, long start, Chain chain){
            context=TreeFellerDebugger.begin(DebugPhase.CASCADE,player,world);
            this.world=world;this.player=player;this.targets=targets;this.start=start;this.chain=chain;
        }
        void scan(){
            try(RegionWork.ReadView ignored=RegionWork.readView()){
            Set<Long> trunks = new LinkedHashSet<>();
            for(TreeConfiguration tree : targets){
                DetectionConfiguration detection = TreeFellerConfiguration.getCombinedDetectionConfiguration(tree);
                ArrayDeque<Long> leaves = new ArrayDeque<>();
                Map<Long,Integer> depths = new HashMap<>();
                if(!matches(world,start,tree.leaves))continue;
                leaves.add(start);depths.put(start,0);
                while(!leaves.isEmpty()){
                    long leaf = leaves.remove();
                    context.decision(DebugLevel.TRACE,leaf,OverlayMark.CANDIDATE,"Cascade search depth="+depths.get(leaf));
                    int depth = depths.get(leaf);
                    for(int[] dir : DIRECT){
                        long pos = BlockPos.getRelative(leaf,dir[0],dir[1],dir[2]);
                        if(!chain.claimed.contains(pos)&&matches(world,pos,tree.trunk))trunks.add(pos);
                    }
                    if(depth>=detection.leaf_detect_range||depths.size()>=64)continue;
                    for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
                        int distance = Math.abs(dx)+Math.abs(dy)+Math.abs(dz);
                        if(distance==0||(!detection.diagonal_leaves&&distance!=1))continue;
                        long pos = BlockPos.getRelative(leaf,dx,dy,dz);
                        if(depths.containsKey(pos)||chain.claimed.contains(pos)||!matches(world,pos,tree.leaves))continue;
                        int previous = world.getLeafDistance(leaf), next = world.getLeafDistance(pos);
                        // v1 walks toward the neighboring trunk, reversing ordinary leaf detection.
                        if(detection.block_data_rules.use_leaf_distance&&previous!=-1&&next!=-1&&next>=previous)continue;
                        if(depths.size()>=64)break;
                        depths.put(pos,depth+1);leaves.add(pos);
                    }
                }
            }
            candidates = new ArrayDeque<>(trunks);
            context.summary("Cascade found "+trunks.size()+" trunk candidates");
            for(long pos : trunks)context.mark(DebugLevel.DETAIL,pos,OverlayMark.CASCADE);
            }
        }
    }
}
