package com.thizthizzydizzy.treefeller.core.test.options.trees;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.test.FixtureOptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.OptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.TestArena;
import com.thizthizzydizzy.treefeller.core.test.TestTrees;
public final class DefaultTreesTests{
    private DefaultTreesTests(){}
    public static void register(ITestPlatform platform){
        FixtureOptionTestSuite defaults = new FixtureOptionTestSuite("trees.defaults");
        for(TestTrees.Kind kind : new TestTrees.Kind[]{TestTrees.Kind.OAK, TestTrees.Kind.SPRUCE, TestTrees.Kind.BIRCH}){
            FixtureOptionTestSuite.Fixture fixture = defaults.addWithDefaults(kind.wood);
            fixture.tree = TestTrees.specimen(kind);
            for(long pos : fixture.tree.blocks.keySet())
                fixture.expect(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), "air");
        }
        FixtureOptionTestSuite.Fixture snowy = defaults.addWithDefaults("snowy-spruce");
        snowy.tree = TestTrees.specimen(TestTrees.Kind.SPRUCE);
        snowy.description = "default configuration | iron axe | expect spruce logs and no snowballs";
        // Look down from outside the crown so the snow and the trunk are in the same shot.
        snowy.cutY = 5;
        snowy.standingHeight = 6;
        snowy.startPitch = 28;
        int snowY = 6;
        int[][] snowPatches = {{-2,-1}, {-1,-2}, {1,-2}, {2,-1}};
        for(int[] patch : snowPatches)snowy.block(patch[0], snowY, patch[1], "snow", null, -1, "air");
        for(long pos : snowy.tree.blocks.keySet())
            snowy.expect(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), "air");
        ITestPlatform.ItemCapture[] capture = new ITestPlatform.ItemCapture[1];
        snowy.before = (ctx, hooks) -> TestArena.onServer(ctx, () -> {
            TestArena arena = defaults.arena();
            for(int[] patch : snowPatches){
                if(!arena.world.isMaterial(snowy.x()+patch[0], arena.floorY+1+snowY, snowy.z()+patch[1], "snow"))
                    throw new AssertionError("Snow layer is missing before the cut at "+patch[0]+","+snowY+","+patch[1]);
            }
            hooks.equipItem(OptionTestSuite.PLAYER, "iron_axe");
            capture[0] = hooks.captureItems(OptionTestSuite.PLAYER);
            defaults.cleanupWith(capture[0]::close);
            return null;
        });
        snowy.after = (ctx, hooks) -> TestArena.onServer(ctx, () -> {
            int snowballs = 0, logs = 0;
            for(ITestPlatform.ItemObservation item : capture[0].items()){
                if(item.material.equals("snowball"))snowballs += item.count;
                if(item.material.equals("spruce_log"))logs += item.count;
            }
            if(snowballs!=0)throw new AssertionError("Expected no snowballs from an iron axe, got "+snowballs);
            if(logs!=snowy.tree.kind.height)throw new AssertionError("Expected "+snowy.tree.kind.height+" spruce logs, got "+logs);
            return null;
        });
        defaults.register(platform);
    }
}
