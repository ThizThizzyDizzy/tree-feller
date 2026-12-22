package com.thizthizzydizzy.treefeller.core.test.options.trees;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.test.FixtureOptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.OptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.TestArena;
import com.thizthizzydizzy.treefeller.core.test.TestTrees;
import java.util.Locale;
public final class DefaultTreesTests{
    private DefaultTreesTests(){}
    public static void register(ITestPlatform platform){
        FixtureOptionTestSuite defaults = new FixtureOptionTestSuite("trees.defaults");
        for(TestTrees.Kind kind : new TestTrees.Kind[]{TestTrees.Kind.OAK, TestTrees.Kind.SPRUCE, TestTrees.Kind.BIRCH}){
            add(defaults, kind.wood, kind);
        }
        if(platform.supportsMaterial("azalea_leaves")&&platform.supportsMaterial("flowering_azalea_leaves")&&platform.supportsMaterial("rooted_dirt")){
            FixtureOptionTestSuite.Fixture azalea = add(defaults, "azalea", TestTrees.Kind.AZALEA);
            azalea.block(0,-1,0,"rooted_dirt",null,-1,"rooted_dirt");
            azalea.description = "default configuration, cut the azalea trunk with a diamond axe";
            azalea.before = (ctx,hooks) -> TestArena.onServer(ctx, () -> {
                hooks.equipItem(OptionTestSuite.PLAYER, "diamond_axe");
                return null;
            });
        }
        for(TestTrees.Kind kind : new TestTrees.Kind[]{TestTrees.Kind.RED_POPLAR, TestTrees.Kind.ORANGE_POPLAR,
                TestTrees.Kind.YELLOW_POPLAR, TestTrees.Kind.CRIMSON, TestTrees.Kind.WARPED}){
            TestTrees.Tree tree = TestTrees.specimen(kind);
            if(tree.blocks.values().stream().allMatch(block -> platform.supportsMaterial(block.material)))
                add(defaults, kind.name().toLowerCase(Locale.ROOT).replace('_','-'), tree);
        }
        FixtureOptionTestSuite.Fixture largeOak = defaults.addWithDefaults("large-oak");
        largeOak.tree = TestTrees.largeOak();
        largeOak.cutY = 2;
        largeOak.description = "default configuration | cut the trunk 2 blocks above its base";
        largeOak.before = (ctx, hooks) -> TestArena.onServer(ctx, () -> {
            hooks.equipItem(OptionTestSuite.PLAYER, "diamond_axe");
            return null;
        });
        defaults.register(platform);
    }
    private static FixtureOptionTestSuite.Fixture add(FixtureOptionTestSuite defaults, String name, TestTrees.Kind kind){
        return add(defaults, name, TestTrees.specimen(kind));
    }
    private static FixtureOptionTestSuite.Fixture add(FixtureOptionTestSuite defaults, String name, TestTrees.Tree tree){
        FixtureOptionTestSuite.Fixture fixture = defaults.addWithDefaults(name);
        fixture.tree = tree;
        for(long pos : fixture.tree.blocks.keySet())
            fixture.expect(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), "air");
        return fixture;
    }
}
