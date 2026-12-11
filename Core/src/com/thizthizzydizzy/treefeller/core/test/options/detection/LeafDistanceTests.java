package com.thizthizzydizzy.treefeller.core.test.options.detection;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.test.*;
import java.util.*;
public final class LeafDistanceTests{
    public static void register(ITestPlatform hooks){
        FixtureOptionTestSuite suite=new FixtureOptionTestSuite("detection.block-data-rules.use-leaf-distance");
        for(boolean use : new boolean[]{true,false}){
            FixtureOptionTestSuite.Fixture f=suite.add(use?"enabled":"disabled",
                    "global.detection.block_data_rules.use_leaf_distance = "+use);
            // Separate arms: increasing distance is accepted; equal/decreasing distance is rejected.
            f.block(1,0,0,"spruce_leaves",null,1,"air").block(2,0,0,"spruce_leaves",null,2,"air");
            f.block(-1,0,0,"spruce_leaves",null,2,"air").block(-2,0,0,"spruce_leaves",null,2,use?"spruce_leaves":"air");
            f.block(0,0,1,"spruce_leaves",null,2,"air").block(0,0,2,"spruce_leaves",null,1,use?"spruce_leaves":"air");
        }
        // Overlapping oak and birch trees with vanilla combined leaf distances: cutting birch first
        // must update adjacent oak leaf distances so cutting oak next leaves no floating leaves.
        FixtureOptionTestSuite.Fixture overlap=suite.add("overlapping",
                "trees = [{ trunk = [oak_log], leaves = [oak_leaves] }, { trunk = [birch_log], leaves = [birch_leaves] }]\n"
                +"global.detection.secondary_tree_verification = true\n"
                +"global.detection.block_data_rules.use_leaf_distance = true");
        TestTrees.Tree oak=TestTrees.specimen(TestTrees.Kind.OAK);
        TestTrees.Tree birch=TestTrees.specimen(TestTrees.Kind.BIRCH);
        overlap.tree=oak;
        overlap.description="overlapping oak+birch (cut birch then oak)";
        Map<Long,TestTrees.Block> combined=new LinkedHashMap<>(oak.blocks);
        for(Map.Entry<Long,TestTrees.Block> e : birch.blocks.entrySet()){
            long pos=BlockPos.getRelative(e.getKey(),3,0,0);
            if(e.getValue().axis!=null||!combined.containsKey(pos))combined.put(pos,e.getValue());
        }
        Map<Long,Integer> distances=new LinkedHashMap<>();
        for(Map.Entry<Long,TestTrees.Block> e : combined.entrySet())
            if(e.getValue().axis!=null)distances.put(e.getKey(),0);
        int[][] neighbors={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for(int d=1;d<=6;d++){
            Map<Long,Integer> next=new LinkedHashMap<>();
            for(Map.Entry<Long,Integer> e : distances.entrySet()){
                if(e.getValue()!=d-1)continue;
                for(int[] n : neighbors){
                    long pos=BlockPos.getRelative(e.getKey(),n[0],n[1],n[2]);
                    TestTrees.Block b=combined.get(pos);
                    if(b!=null&&b.material.endsWith("_leaves")&&!distances.containsKey(pos))next.put(pos,d);
                }
            }
            distances.putAll(next);
        }
        for(Map.Entry<Long,TestTrees.Block> e : combined.entrySet()){
            long pos=e.getKey();
            TestTrees.Block b=e.getValue();
            int dist=b.material.endsWith("_leaves")?distances.getOrDefault(pos,7):-1;
            overlap.block(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),b.material,b.axis,dist,"air");
        }
        overlap.before=(ctx,p) -> {
            TestArena arena=suite.arena();
            ctx.teleportPlayer(OptionTestSuite.PLAYER,overlap.x()+3.5,arena.floorY+1,overlap.z()-3.5,0.0,0.0);
            TestArena.onServer(ctx,() -> {p.showTestStatus(OptionTestSuite.PLAYER,"detection.block-data-rules.use-leaf-distance | overlapping | cut birch first");return null;});
            ctx.breakBlock(overlap.x()+3,arena.floorY+1,overlap.z());
            arena.assertLogsRemoved(birch,overlap.x()+3,overlap.z());
            ctx.waitTicks(10);
            ctx.teleportPlayer(OptionTestSuite.PLAYER,overlap.x()+0.5,arena.floorY+1,overlap.z()-3.5,0.0,0.0);
        };
        suite.register(hooks);
    }
}
