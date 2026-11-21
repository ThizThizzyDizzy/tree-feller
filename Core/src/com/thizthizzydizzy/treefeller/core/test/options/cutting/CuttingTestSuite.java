package com.thizthizzydizzy.treefeller.core.test.options.cutting;
import com.thizthizzydizzy.mcautotester.mod.core.TestContext;
import com.thizthizzydizzy.treefeller.core.concurrent.RegionWork;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.test.*;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Independent specimens, shared setup, real client actions and server-side outcome checks. */
final class CuttingTestSuite{
    private final OptionTestSuite suite;
    private final TestTrees.Tree tree = TestTrees.specimen(TestTrees.Kind.SPRUCE);
    private TestArena arena;
    private Runnable restorePickup;
    private int fixtures;
    private final String option;
    CuttingTestSuite(String option){
        this.option = option;
        suite = new OptionTestSuite("cutting."+option).lifecycle(this::prepare, this::finish, (ctx,hooks) -> TestArena.onServer(ctx,() -> {if(restorePickup!=null){restorePickup.run();restorePickup=null;}return null;}));
    }
    // remainingLogs: -1 means refused, otherwise exact number of surviving logs.
    CuttingTestSuite add(String name, String config, String item, int cutHeight, int remainingLogs, int damage, int count){
        return add(name, config, item, cutHeight, remainingLogs, damage, count, null, 0);
    }
    CuttingTestSuite add(String name, String config, String item, int cutHeight, int remainingLogs, int damage, int count, Integer leafRange, int delay){
        int x = fixtures++*8;
        suite.add(name, "global.detection.decorations = [{ blocks = [glowstone], direction = SIDE }]\n"+config, (ctx, hooks) -> {
            TestArena.onServer(ctx, () -> {
                hooks.preparePlayer(OptionTestSuite.PLAYER, true);
                hooks.equipItem(OptionTestSuite.PLAYER, item);
                if(option.equals("stacked-tools"))hooks.setToolCount(OptionTestSuite.PLAYER, 2);
                return null;
            });
            ctx.teleportPlayer(OptionTestSuite.PLAYER, x+0.5, arena.floorY+1, -1.5, 0.0, 0.0);
            TestArena.onServer(ctx, () -> {
                hooks.showTestStatus(OptionTestSuite.PLAYER, "cutting."+option+" | "+config.replace("global.cutting.", "").replace('\n', ';')
                        +" | "+name+" | cut ("+x+","+(arena.floorY+1+cutHeight)+",2), height="+cutHeight);
                return null;
            });
            if(delay>0){
                AnimationObservation observation = new AnimationObservation(x, delay, hooks);
                TestArena.onServer(ctx, () -> {observation.capture=hooks.captureItems(OptionTestSuite.PLAYER);observation.poll(); return null;});
                try{
                    ctx.breakBlock(x, arena.floorY+1+cutHeight, 2);
                    observation.await();
                }finally{TestArena.onServer(ctx,() -> {observation.active=false;observation.capture.close();return null;});}
            }else ctx.breakBlock(x, arena.floorY+1+cutHeight, 2);
            if(remainingLogs==-1)arena.assertOnlyLogRemoved(tree, x, 2, 0, cutHeight, 0);
            else TestArena.onServer(ctx, () -> {
                int remaining = 0;
                for(int y = 0; y<8; y++)if(arena.world.isMaterial(x, arena.floorY+1+y, 2, "spruce_log"))remaining++;
                if(remaining!=remainingLogs)throw new AssertionError("Expected "+remainingLogs+" remaining logs, got "+remaining);

                if(option.equals("leave-stump"))for(int y = 0; y<8; y++){
                    boolean expected = remainingLogs>0&&y<cutHeight;
                    if(arena.world.isMaterial(x, arena.floorY+1+y, 2, "spruce_log")!=expected)
                        throw new AssertionError("Incorrect stump at height "+y);
                }
                if(remainingLogs>0&&!option.equals("leave-stump"))for(int y = 0; y<8; y++){
                    if(arena.world.isMaterial(x, arena.floorY+1+y, 2, "spruce_log")!=(y>=8-remainingLogs))
                        throw new AssertionError("Incorrect partial cut at height "+y);
                }
                return null;
            });
            if(leafRange!=null||remainingLogs<=0||option.equals("leave-stump"))TestArena.onServer(ctx, () -> {
                for(Map.Entry<Long, TestTrees.Block> entry : tree.blocks.entrySet()){
                    TestTrees.Block block = entry.getValue();
                    if(block.axis!=null)continue;
                    long pos = entry.getKey();
                    boolean remains = remainingLogs==-1||(leafRange!=null&&block.leafDistance>leafRange);
                    if(arena.world.isMaterial(x+BlockPos.getX(pos), arena.floorY+1+BlockPos.getY(pos), 2+BlockPos.getZ(pos), block.material)!=remains)
                        throw new AssertionError("Incorrect leaf selection at "+BlockPos.getX(pos)+","+BlockPos.getY(pos)+","+BlockPos.getZ(pos));
                }
                return null;
            });
            if(option.equals("leave-stump"))assertMaterial(ctx, x+1, 0, "glowstone", remainingLogs>0);
            if(remainingLogs==-1)assertMaterial(ctx, x+1, 0, "glowstone", true);
            if(remainingLogs>=0&&!option.equals("leave-stump"))assertMaterial(ctx, x+1, 0, "glowstone", false);
            if(remainingLogs>0&&!option.equals("leave-stump")){
                assertMaterial(ctx, x+1, 2, "spruce_leaves", false);
                assertMaterial(ctx, x+1, 7, "spruce_leaves", true);
            }
            if(damage>=0)TestArena.onServer(ctx, () -> {
                IItemConnector tool = hooks.tool(OptionTestSuite.PLAYER);
                if(tool.getCount()!=count)throw new AssertionError("Expected tool count "+count+", got "+tool.getCount());
                if(count>0&&tool.getMaxDurability()-tool.getCurrentDurability()!=damage)
                    throw new AssertionError("Expected tool damage "+damage+", got "+(tool.getMaxDurability()-tool.getCurrentDurability()));
                return null;
            });
        });
        return this;
    }
    int leaves(){return (int)tree.blocks.values().stream().filter(b -> b.axis==null).count();}
    void register(ITestPlatform platform){suite.register(platform);}
    /** Observe server ticks so client/network latency cannot consume the short animation delay. */
    private final class AnimationObservation{
        final int x, delay;
        final CompletableFuture<Void> finished = new CompletableFuture<>();
        volatile boolean active = true;
        long firstTick = -1, secondTick = -1, tick;
        int previousCutLogs;
        ITestPlatform.ItemCapture capture;
        final ITestPlatform hooks;
        AnimationObservation(int x, int delay, ITestPlatform hooks){this.x = x; this.delay = delay;this.hooks=hooks;}
        void poll(){
            if(!active)return;
            tick++;
            try{
                if(RegionWork.busy(hooks.playerState(OptionTestSuite.PLAYER))){TestArena.schedule(this::poll);return;}
                int cutLogs = 0;
                for(int y = 0; y<8; y++)if(!arena.world.isMaterial(x, arena.floorY+1+y, 2, "spruce_log"))cutLogs++;
                if(cutLogs>0){
                    int drops=0;
                    for(ITestPlatform.ItemObservation item:capture.items())if(item.material.equals("spruce_log")&&item.x>=x-3&&item.x<=x+3&&item.z>=-1&&item.z<=5)drops+=item.count;
                    // Sponge publishes scheduled spawns when the native task phase closes.
                    // Require every previous tick's cut to have its drops, with no extras.
                    if(drops<previousCutLogs||drops>cutLogs)throw new AssertionError("Expected drops for "+previousCutLogs+" to "+cutLogs+" cut logs, got "+drops);
                    previousCutLogs=cutLogs;
                    if(firstTick<0)firstTick = tick;
                    if(cutLogs>=2&&secondTick<0)secondTick = tick;
                    if(cutLogs==8&&drops==8){
                        long elapsed = secondTick-firstTick;
                        // Events and scheduled observations can straddle one server tick.
                        if(elapsed<delay-1||elapsed>delay+1)
                            throw new AssertionError("Expected layer delay "+delay+" ticks, observed "+elapsed);
                        finished.complete(null);
                        active = false;
                        return;
                    }
                }
                TestArena.schedule(this::poll);
            }catch(Throwable ex){active = false; finished.completeExceptionally(ex);}
        }
        void await(){
            try{finished.get(60, TimeUnit.SECONDS);}
            catch(Exception ex){throw new IllegalStateException("Animation observation failed: "+(ex.getCause()==null?ex:ex.getCause()), ex);}
        }
    }
    private void assertMaterial(TestContext ctx, int x, int y, String material, boolean present){
        TestArena.onServer(ctx, () -> {
            if(arena.world.isMaterial(x, arena.floorY+1+y, 2, material)!=present)
                throw new AssertionError("Expected "+material+" present="+present+" at "+x+","+y);
            return null;
        });
    }
    private void prepare(TestContext ctx, ITestPlatform hooks){
        restorePickup=TestArena.onServer(ctx,() -> hooks.preventItemPickup(OptionTestSuite.PLAYER));
        arena = TestArena.setup(ctx, hooks, OptionTestSuite.PLAYER, -4, -6, Math.max(20, fixtures*8+4), 99);
        int[][] origins = new int[fixtures][2];
        for(int i = 0; i<fixtures; i++)origins[i] = new int[]{i*8, 2};
        arena.spawnAll(tree, origins);
        TestArena.onServer(ctx, () -> {
            arena.world.removeDroppedItems(arena.minX-16,arena.floorY-16,arena.minZ-16,arena.minX+arena.size+16,arena.world.maxHeight(),arena.minZ+arena.size+16);
            for(int i = 0; i<fixtures; i++)arena.world.setBlock(i*8+1, arena.floorY+1, 2, "glowstone", null, -1);
            return null;
        });
    }
    private void finish(TestContext ctx, ITestPlatform hooks){
        TestArena.onServer(ctx, () -> {hooks.prepareCamera(OptionTestSuite.PLAYER); return null;});
        ctx.teleportPlayer(OptionTestSuite.PLAYER, (fixtures-1)*4+0.5, arena.floorY+20, -5.5, 0.0, 65.0);
        ctx.waitTicks(40);
    }
}
