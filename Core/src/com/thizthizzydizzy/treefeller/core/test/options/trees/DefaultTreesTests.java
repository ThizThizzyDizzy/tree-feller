package com.thizthizzydizzy.treefeller.core.test.options.trees;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.test.FixtureOptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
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
        defaults.register(platform);
    }
}
