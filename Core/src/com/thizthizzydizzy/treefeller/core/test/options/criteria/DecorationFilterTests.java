package com.thizthizzydizzy.treefeller.core.test.options.criteria;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestTrees;
public final class DecorationFilterTests{
    private DecorationFilterTests(){}
    public static void register(ITestPlatform platform){
        TestTrees.Tree tree = TestTrees.specimen(TestTrees.Kind.OAK);
        // Both materials are detectable decorations, so failures cannot come from detection.
        String other = platform.supportsMaterial("sea_lantern")?"sea_lantern":"gold_block";
        String detection = "global.detection.decorations = [{ blocks = [glowstone, "+other+"], direction = SIDE }]\n";
        new CriteriaTestSuite("decoration-filter.required")
                .add("present", detection+"global.criteria.decoration-filter.required = [glowstone]", tree, true, "glowstone")
                .add("missing", detection+"global.criteria.decoration-filter.required = [glowstone]", tree, false, other)
                .register(platform);
        new CriteriaTestSuite("decoration-filter.blacklist")
                .add("absent", detection+"global.criteria.decoration-filter.blacklist = [glowstone]", tree, true, other)
                .add("present", detection+"global.criteria.decoration-filter.blacklist = [glowstone]", tree, false, "glowstone")
                .register(platform);
    }
}
