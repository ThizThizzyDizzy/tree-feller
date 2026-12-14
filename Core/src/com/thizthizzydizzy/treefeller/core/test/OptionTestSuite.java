package com.thizthizzydizzy.treefeller.core.test;
import com.thizthizzydizzy.mcautotester.mod.api.MCAutoTesterAPI;
import com.thizthizzydizzy.mcautotester.mod.core.TestContext;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.event.TreeFellerEvents;
import com.thizthizzydizzy.treefeller.core.config.ConfigReader;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
/** One config option, with independently selectable end-to-end scenarios. */
public final class OptionTestSuite{
    public static final String PLAYER = "testplayer";
    private final String name;
    private final Map<String, Scenario> scenarios = new LinkedHashMap<>();
    private Test prepare = (ctx, platform) -> {};
    private Test finish = (ctx, platform) -> {};
    private Test cleanup = (ctx, platform) -> {};
    public OptionTestSuite(String optionPath){
        name = "treefeller-option-"+optionPath.replace('.', '-');
    }
    public OptionTestSuite add(String name, String config, Test test){
        return add(name, () -> config, test);
    }
    public OptionTestSuite add(String name, Supplier<String> config, Test test){
        if(scenarios.containsKey(name))throw new IllegalArgumentException("Duplicate scenario: "+name);
        scenarios.put(name, new Scenario(config, test));
        return this;
    }
    /** Shared fixture setup, one final camera check, and unconditional temporary-block cleanup. */
    public OptionTestSuite lifecycle(Test prepare, Test finish, Test cleanup){
        this.prepare = prepare;
        this.finish = finish;
        this.cleanup = cleanup;
        return this;
    }
    public void register(ITestPlatform platform){
        MCAutoTesterAPI.register(name, ctx -> {
            if(skipUnavailable(ctx,platform))return;
            ctx.waitForJoin(PLAYER);
            batch(ctx, platform, scenarios);
            ctx.success();
        }, true);
        for(Map.Entry<String, Scenario> entry : scenarios.entrySet()){
            MCAutoTesterAPI.register(name+"-"+entry.getKey(), ctx -> {
                if(skipUnavailable(ctx,platform))return;
                ctx.waitForJoin(PLAYER);
                Map<String, Scenario> selected = new LinkedHashMap<>();
                selected.put(entry.getKey(), entry.getValue());
                batch(ctx, platform, selected);
                ctx.success();
            }, true);
        }
    }
    private boolean skipUnavailable(TestContext ctx,ITestPlatform platform){
        TestFeature feature=null;
        if(name.startsWith("treefeller-option-bukkit-"))feature=TestFeature.BUKKIT_INTEGRATION;
        else if(name.equals("treefeller-option-blocks-nbt"))feature=TestFeature.BUKKIT_PERSISTENT_BLOCK_TAGS;
        else if(name.equals("treefeller-option-item-custom-model-data"))feature=TestFeature.CUSTOM_MODEL_DATA;
        else if(name.equals("treefeller-option-detection-block-data-rules-use-leaf-distance"))feature=TestFeature.LEAF_DISTANCE;
        else if(name.equals("treefeller-option-result-effects-size"))feature=TestFeature.DUST_PARTICLE_SIZE;
        else if(name.equals("treefeller-option-messages-actionbar"))feature=TestFeature.ACTIONBAR;
        else if(name.equals("treefeller-option-result-effects")
                || name.equals("treefeller-option-result-effects-chance")
                || name.equals("treefeller-option-result-effects-location")
                || name.equals("treefeller-option-result-effects-filter")
                || name.equals("treefeller-option-result-effects-permanent")
                || name.equals("treefeller-option-result-effects-tags"))feature=TestFeature.MARKER_ENTITIES;
        if(feature==null||platform.supports(feature))return false;
        String reason="SKIP: "+name+" requires "+feature+", unavailable on this platform/version";
        ctx.log(reason);
        ctx.reportResult(true,reason);
        return true;
    }
    private void batch(TestContext ctx, ITestPlatform platform, Map<String, Scenario> selected){
        ITestPlatform.ITestWorld world=TestArena.onServer(ctx,() -> platform.world(PLAYER));
        boolean mobSpawning=TestArena.onServer(ctx,() -> {
            boolean previous=world.mobSpawning();
            world.setMobSpawning(false);
            return previous;
        });
        Runnable restoreTicks=null;
        try{
            restoreTicks=TestArena.onServer(ctx,platform::freezeRandomTicks);
            prepare.run(ctx, platform);
            for(Map.Entry<String, Scenario> entry : selected.entrySet())run(ctx, platform, entry.getKey(), entry.getValue());
            cleanup.run(ctx, platform);
            finish.run(ctx, platform);
        }finally{
            try{cleanup.run(ctx, platform);}
            finally{
                Runnable restore=restoreTicks;
                TestArena.onServer(ctx,() -> {
                    try{if(restore!=null)restore.run();}
                    finally{world.setMobSpawning(mobSpawning);}
                    return null;
                });
            }
        }
    }
    private void run(TestContext ctx, ITestPlatform platform, String scenarioName, Scenario scenario){
        ctx.log(name+" / "+scenarioName);
        TreeFellerConfiguration previous = TestArena.onServer(ctx, () -> {
            TreeFellerConfiguration fresh = ConfigReader.readFromString(scenario.config.get());
            TreeFellerConfiguration old = TreeFellerCore.config;
            TreeFellerCore.config = fresh;
            return old;
        });
        long failures=TreeFellerEvents.failureCount();
        try{
            scenario.test.run(ctx, platform);
            if(TreeFellerEvents.failureCount()!=failures)throw new AssertionError("Event listener failed during "+name+" / "+scenarioName,TreeFellerEvents.lastFailure());
            ctx.log("PASS: "+name+" / "+scenarioName);
        }finally{
            TestArena.onServer(ctx, () -> {TreeFellerCore.config = previous; return null;});
        }
    }
    @FunctionalInterface
    public interface Test{
        void run(TestContext ctx, ITestPlatform platform);
    }
    private static final class Scenario{
        final Supplier<String> config;
        final Test test;
        Scenario(Supplier<String> config, Test test){this.config = config; this.test = test;}
    }
}
