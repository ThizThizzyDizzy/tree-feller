package com.thizthizzydizzy.treefeller.core.test;
import com.thizthizzydizzy.mcautotester.mod.api.MCAutoTesterAPI;
import com.thizthizzydizzy.mcautotester.mod.core.TestContext;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.config.ConfigReader;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
/** Real-region integration tests, with shared intact fixtures and one final camera view. */
public final class FoliaTestSequences{
    public interface Hooks{
        IWorldConnector world();
        Runnable compactView(int chunks);
        Runnable freezeRandomTicks();
        String diagnostics();
        String serverVersion();
        CompletableFuture<Void> load(int x,int z);
        CompletableFuture<Void> release(int x,int z);
        CompletableFuture<Void> at(long pos,Runnable action);
    }
    public static void register(ITestPlatform platform,Hooks hooks){
        MCAutoTesterAPI.register("treefeller-folia-cross-region",ctx -> run(ctx,platform,hooks,new int[]{2,34,18}),true);
        MCAutoTesterAPI.register("treefeller-folia-cross-region-accepted",ctx -> run(ctx,platform,hooks,new int[]{2}),true);
        MCAutoTesterAPI.register("treefeller-folia-cross-region-refused",ctx -> run(ctx,platform,hooks,new int[]{34}),true);
        MCAutoTesterAPI.register("treefeller-folia-cross-region-falling",ctx -> run(ctx,platform,hooks,new int[]{18}),true);
    }
    private static void run(TestContext ctx,ITestPlatform platform,Hooks hooks,int[] rows) throws Exception{
        boolean oldRegionizer=hooks.serverVersion().startsWith("1.19.4");
        int distance=oldRegionizer?16384:8192;
        int chunks=distance>>4;
        String player=OptionTestSuite.PLAYER;
        ctx.waitForJoin(player);
        Runnable[] restoreEnvironment={() -> {}};
        Runnable restoreView=TestArena.onServer(ctx,() -> hooks.compactView(2));
        try{
        TestArena far=TestArena.setup(ctx,platform,player,distance-4,-6,56,285);
        TestArena.onServer(ctx,() -> {for(int x=distance-4;x<distance+52;x++)for(int z=-6;z<50;z++)far.world.setBlock(x,285,z,"dirt",null,-1);return null;});
        TestTrees.Tree tree=TestTrees.specimen(TestTrees.Kind.WARPED,8);
        far.spawnAll(tree,new int[][]{{distance,2},{distance,34},{distance,18}});
        TestArena source=TestArena.setup(ctx,platform,player,-4,-6,56,285);
        TestArena.onServer(ctx,() -> {boolean mobs=source.world.mobSpawning(),cycle=source.world.daylightCycle();restoreEnvironment[0]=() -> {source.world.setMobSpawning(mobs);source.world.setDaylightCycle(cycle);};source.world.setMobSpawning(false);source.world.setDaylightCycle(false);source.world.daylight();source.world.removeDroppedItems(-4,285,-6,52,source.world.maxHeight(),50);for(int x=-4;x<52;x++)for(int z=-6;z<50;z++)source.world.setBlock(x,285,z,"dirt",null,-1);return null;});
        List<CompletableFuture<Void>> work=new ArrayList<>();
        ctx.log("Loading root bridge chunks");
        for(int x=0;x<chunks;x++){
            for(int z=0;z<=2;z++)work.add(hooks.load(x,z));
            if(oldRegionizer){
                // Avoid overlapping region merges in the first Folia regionizer.
                CompletableFuture.allOf(work.toArray(new CompletableFuture[0])).get(240,TimeUnit.SECONDS);
                work.clear();
                hooks.at(BlockPos.toPos(x*16,286,0),() -> {}).get(30,TimeUnit.SECONDS);
            }
        }
        CompletableFuture.allOf(work.toArray(new CompletableFuture[0])).get(240,TimeUnit.SECONDS);
        work.clear();
        ctx.log("Placing root bridges");
        for(int chunk=0;chunk<chunks;chunk++){
            final int first=chunk*16;
            for(int z:new int[]{2,18,34}){
                final int row=z;
                work.add(hooks.at(BlockPos.toPos(first,286,row),() -> {
                    for(int x=first;x<first+16;x++){
                        source.world.setBlock(x,286,row,"polished_basalt",BlockAxis.Y,-1);
                        for(int dz=-1;dz<=1;dz++)source.world.setBlock(x,285,row+dz,"stone",null,-1);
                    }
                }));
            }
        }
        CompletableFuture.allOf(work.toArray(new CompletableFuture[0])).get(240,TimeUnit.SECONDS);
        work.clear();
        ctx.log("Releasing bridge chunks for region splitting");
        // Give Folia enough sections to recalculate and split after bridge tickets are released.
        for(int x=0;x<16;x++)for(int z=1;z<=4;z++)work.add(hooks.load(x*8,z*8));
        CompletableFuture.allOf(work.toArray(new CompletableFuture[0])).get(240,TimeUnit.SECONDS);
        work.clear();
        for(int x=0;x<16;x++)for(int z=1;z<=4;z++)work.add(hooks.release(x*8,z*8));
        for(int x=4;x<chunks-4;x++)for(int z=0;z<=2;z++)work.add(hooks.release(x,z));
        CompletableFuture.allOf(work.toArray(new CompletableFuture[0])).get(240,TimeUnit.SECONDS);
        ctx.teleportPlayer(player,.5,286,-1.5,0.0,0.0);
        long splitDeadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(90);
        while(TestArena.onServer(ctx,() -> hooks.world().canAccess(BlockPos.toPos(distance,286,2)))){
            if(System.nanoTime()>splitDeadline)throw new AssertionError("Fixture regions did not split: "+TestArena.onServer(ctx,hooks::diagnostics));
            ctx.waitTicks(10);
        }
        String base="trees=[{trunk=[warped_stem],leaves=[warped_wart_block,shroomlight],roots=[polished_basalt],saplings=[oak_sapling],max_saplings=1}]\n"
            +"tools=[{item=iron_pickaxe}]\nglobal.detection.root_distance="+distance+"\n"
            +"global.detection.leaf_detect_range=16\nglobal.cutting.leaf_break_range=16\nglobal.detection.separate_trunks=false\nglobal.detection.secondary_tree_verification=false\n"
            +"global.detection.block_data_rules.ignore_parallel_trunk_pillars=false\n"
            +"global.criteria.required_leaves=null\nglobal.criteria.required_trunk.max=null\n"
            +"global.criteria.trunk_max_horizontal_line=null\nglobal.criteria.trunk_vertical_ratio=null\n"
            +"global.criteria.height_ratio=null\nglobal.result.leaves_drop_chance=0\n"
            +"global.result.drop_to_inventory=true\nglobal.result.sapling_replant.enable=false\n";
        TreeFellerConfiguration previous=TreeFellerCore.config;
        try{
            for(int row:rows){
                final boolean accepted=row!=34;
                String config=base+(accepted?"":"global.criteria.required_trunk.min=20\n")
                    +(row==2?"global.result.sapling_replant {enable=true,use_tree_saplings=false,use_inventory_saplings=true,spawn_saplings=false,grasses=[dirt]}\n":"")
                    +(row==18?"global.breaking.trunk-behavior.fall-as-entities=true\nglobal.breaking.trunk-behavior.landing=INVENTORY\n":"");
                TestArena.onServer(ctx,() -> {
                    TreeFellerCore.config=ConfigReader.readFromString(config+"debug {chat=true,text_level=USER}\n");
                    platform.preparePlayer(player,true);
                    platform.equipItem(player,"iron_pickaxe");
                    if(row==2)platform.setInventoryItem(player,9,"oak_sapling",1);
                    return null;
                });
                ctx.teleportPlayer(player,.5,286,row-3.5,0.0,0.0);
                long regionDeadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(90);
                while(TestArena.onServer(ctx,() -> hooks.world().canAccess(BlockPos.toPos(distance,286,row)))){
                    if(System.nanoTime()>regionDeadline)throw new AssertionError("Tree endpoints are not independently ticking");
                    ctx.waitTicks(10);
                }
                ITestPlatform.ItemCapture rootLoot=TestArena.onServer(ctx,() -> platform.captureItems(player));
                try{
                TestArena.onServer(ctx,() -> {
                    platform.showTestStatus(player,"cross-region | "+(row==18?"remote falling entities to inventory":accepted?"root distance="+distance+", accepted":"root distance="+distance+", criteria refused")+" | cut 0,286,"+row);
                    return null;
                });
                ctx.breakBlock(0,286,row,30000);
                long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(900);
                while(TestArena.onServerNow(ctx,() -> RegionWork.busy(platform.playerState(player)))){
                    if(System.nanoTime()>deadline)throw new AssertionError("Cross-region fell did not complete");
                }
                if(row==2){
                    AtomicBoolean planted=new AtomicBoolean();
                    while(!planted.get()){
                        hooks.at(BlockPos.toPos(distance,286,row),() -> planted.set(far.world.isMaterial(distance,286,row,"oak_sapling"))).get(30,TimeUnit.SECONDS);
                        if(System.nanoTime()>deadline)throw new AssertionError("Cross-region inventory replant did not complete");
                        if(!planted.get())ctx.waitTicks(2);
                    }
                }
                if(row==18){
                    while(TestArena.onServer(ctx,() -> platform.inventoryItemCount(player,"warped_stem"))<8){
                        if(System.nanoTime()>deadline)throw new AssertionError("Cross-region falling delivery did not complete");
                        ctx.waitTicks(5);
                    }
                }
                hooks.at(BlockPos.toPos(distance,286,row),() -> {
                    for(Map.Entry<Long,TestTrees.Block> entry:tree.blocks.entrySet()){
                        long pos=entry.getKey();
                        String expected=row==2&&pos==BlockPos.toPos(0,0,0)?"oak_sapling":accepted?"air":entry.getValue().material;
                        if(!far.world.isMaterial(distance+BlockPos.getX(pos),286+BlockPos.getY(pos),row+BlockPos.getZ(pos),expected))
                            throw new AssertionError("Unexpected remote tree block at "+pos+" for row "+row+", expected="+expected+", actual="+hooks.world().material(BlockPos.toPos(distance+BlockPos.getX(pos),286+BlockPos.getY(pos),row+BlockPos.getZ(pos))));
                    }
                }).get(30,TimeUnit.SECONDS);
                TestArena.onServer(ctx,() -> {
                    if(row==2&&platform.inventoryItemCount(player,"oak_sapling")!=0)throw new AssertionError("Inventory sapling was not consumed exactly once");
                    int expected=accepted?8:0;
                    if(platform.inventoryItemCount(player,"warped_stem")!=expected)throw new AssertionError("Expected "+expected+" stems, got "+platform.inventoryItemCount(player,"warped_stem"));
                    int damage=platform.tool(player).getMaxDurability()-platform.tool(player).getCurrentDurability();
                    if(damage!=(accepted?9:1))throw new AssertionError("Wrong tool cost "+damage);
                    int roots=0;
                    for(ITestPlatform.ItemObservation item:rootLoot.items())
                        if(item.material.equals("polished_basalt")&&item.x>=-3&&item.x<=4&&item.y>=285&&item.y<=300&&item.z>=row-3&&item.z<=row+3)roots+=item.count;
                    if(roots!=1)throw new AssertionError("Expected one vanilla initiating root drop, got "+roots);
                    return null;
                });
                ctx.log("PASS cross-region row "+row);
                }finally{TestArena.onServerNow(ctx,() -> {rootLoot.close();return null;});}
            }
            TestArena.onServer(ctx,() -> {hooks.compactView(4);platform.prepareCamera(player);return null;});
            ctx.teleportPlayer(player,distance+.5,300,12.5,0.0,30.0);ctx.waitTicks(40);
            ctx.success();
        }finally{TestArena.onServer(ctx,() -> {TreeFellerCore.config=previous;return null;});}
        }finally{TestArena.onServer(ctx,() -> {restoreEnvironment[0].run();restoreView.run();return null;});}
    }
}
