package com.thizthizzydizzy.treefeller.core.concurrent;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.trigger.TreeFellerTrigger;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.*;
/** Serial asynchronous coordination. Only coordinator threads may await native ownership hand-offs. */
public final class RegionWork{
    private static final ThreadLocal<Job> current=new ThreadLocal<>();
    private static final ThreadLocal<AccessCheck> accessCheck=new ThreadLocal<>();
    private static final Set<IPlayerConnector> pending=ConcurrentHashMap.newKeySet();
    private static final Set<Job> runningJobs=ConcurrentHashMap.newKeySet();
    private static ExecutorService workers;
    private static volatile boolean accepting=true;
    private static volatile long epoch;
    public static synchronized void open(){accepting=true;epoch++;}
    public static synchronized void close(){accepting=false;epoch++;pending.clear();runningJobs.clear();if(workers!=null){workers.shutdownNow();workers=null;}}
    private static synchronized boolean execute(Runnable action){
        if(!accepting)return false;
        if(workers==null)workers=Executors.newFixedThreadPool(Math.max(2,Math.min(8,Runtime.getRuntime().availableProcessors())),run -> {
            Thread thread=new Thread(run,"TreeFeller region coordinator");thread.setDaemon(true);return thread;
        });
        workers.execute(action);return true;
    }
    private RegionWork(){}
    private static void failure(String message,Throwable error){
        StringWriter text=new StringWriter();error.printStackTrace(new PrintWriter(text));
        TreeFellerCore.connector.log(message+text);
    }
    public static Job current(){return current.get();}
    /** Detection is read-only; incomplete synchronous results are discarded before cutting. */
    public static final class AccessCheck implements AutoCloseable{
        private final AccessCheck previous=accessCheck.get();
        private boolean incomplete;
        private AccessCheck(){accessCheck.set(this);}
        public boolean incomplete(){return incomplete;}
        @Override public void close(){accessCheck.set(previous);if(previous!=null)previous.incomplete|=incomplete;}
    }
    public static AccessCheck checkAccess(){return new AccessCheck();}
    public static boolean scanIncomplete(){AccessCheck check=accessCheck.get();return check!=null&&check.incomplete;}
    /** No foreign block is read. The caller supplies a neutral, read-only scan result. */
    public static boolean unavailable(IWorldConnector world,long pos){
        AccessCheck check=accessCheck.get();
        if(check==null)return false;
        if(check.incomplete||!world.canAccess(pos)){check.incomplete=true;return true;}
        return false;
    }
    public static boolean busy(IPlayerConnector player){return pending.contains(player);}
    public static boolean working(IPlayerConnector player){return busy(player)||runningJobs.stream().anyMatch(job -> job.player.equals(player));}
    public static <T> T await(CompletableFuture<T> result){
        if(current()==null)throw new IllegalStateException("Region hand-offs may only be awaited by a coordinator");
        try{return result.get(60,TimeUnit.SECONDS);}
        catch(InterruptedException ex){Thread.currentThread().interrupt();throw new IllegalStateException(ex);}
        catch(ExecutionException ex){Throwable cause=ex.getCause();if(cause instanceof RuntimeException)throw (RuntimeException)cause;if(cause instanceof Error)throw (Error)cause;throw new IllegalStateException(cause);}
        catch(TimeoutException ex){throw new IllegalStateException("Timed out waiting for a ticking region",ex);}
    }
    public static ReadView readView(){return new ReadView(current());}
    public static final class ReadView implements AutoCloseable{
        private final Job job;private final boolean previous;
        ReadView(Job job){this.job=job;previous=job!=null&&job.snapshotReads;if(job!=null)job.snapshotReads=true;}
        @Override public void close(){if(job!=null)job.snapshotReads=previous;}
    }
    public static Runnable wrap(Runnable action){return wrap(action,() -> {})[0];}
    /** Action and retirement are alternative completions of one scheduled callback. */
    public static Runnable[] wrap(Runnable action,Runnable retired){
        Job job=current();
        if(job==null)return new Runnable[]{action,retired};
        synchronized(job.actions){job.scheduled++;runningJobs.add(job);}
        AtomicBoolean completed=new AtomicBoolean();
        Function<Runnable,Runnable> completion=callback -> () -> {
            if(!completed.compareAndSet(false,true))return;
            job.submit(() -> {
                try{callback.run();}
                finally{synchronized(job.actions){job.scheduled--;}}
            });
        };
        return new Runnable[]{completion.apply(action),completion.apply(retired)};
    }
    public static void coordinate(IPlayerConnector player,IWorldConnector world,Runnable action){
        Job job=current();if(job==null)job=new Job(player,world);
        job.submit(action);
    }
    /** Native hooks capture the original block/tool/loot before vanilla finishes the initiating break. */
    public interface FallingSpawn{
        FallingBlockHandle spawn(BiConsumer<Long,Float> impact,LongConsumer failed);
    }
    public static FallingBlockHandle falling(FallingSpawn spawn,BiConsumer<Long,Float> impact,LongConsumer failed){
        Job job=current();
        if(job==null)return spawn.spawn(impact,failed);
        CoordinatedFalling handle=new CoordinatedFalling();
        handle.nativeHandle=spawn.spawn((pos,distance) -> {
            handle.impactPending=true;
            job.submit(() -> {try{impact.accept(pos,distance);}finally{handle.impactPending=false;}});
        },pos -> job.submit(() -> failed.accept(pos)));
        return handle;
    }
    private static final class CoordinatedFalling implements FallingBlockHandle{
        volatile FallingBlockHandle nativeHandle;
        volatile boolean impactPending;
        @Override public boolean alive(){if(impactPending)return true;boolean alive=nativeHandle.alive();return alive||impactPending;}
        @Override public FallVector position(){return nativeHandle.position();}
        @Override public FallVector velocity(){return nativeHandle.velocity();}
        @Override public void hold(FallVector position){nativeHandle.hold(position);}
        @Override public void release(FallVector velocity){nativeHandle.release(velocity);}
        @Override public void keepAlive(){nativeHandle.keepAlive();}
        @Override public void remove(){nativeHandle.remove();}
        @Override public void damageOverlappingEntities(float amount){nativeHandle.damageOverlappingEntities(amount);}
        @Override public void schedule(int delay,Runnable action){nativeHandle.schedule(delay,action);}
        @Override public void schedule(int delay,Runnable action,Runnable retired){nativeHandle.schedule(delay,action,retired);}
    }
    public interface OriginalBreak{
        IItemConnector tool();
        IItemConnector afterTool();
        default void afterVanilla(){}
        boolean toolUnchanged();
        void refused();
    }
    public static void fell(IPlayerConnector player,IWorldConnector world,long pos,OriginalBreak original){
        if(!pending.add(player))return;
        Job job=new Job(player,world);job.origin=pos;job.original=original;
        // The initiating block and vanilla tool change must finish before planning starts.
        player.schedule(1,() -> {original.afterVanilla();job.submit(() -> {
            try{
                for(int attempt=0;attempt<4;attempt++){
                    job.retryPlanning=false;
                    TreeFellerTrigger.triggerAsync(player,world,pos);
                    if(!job.retryPlanning||!job.valid()||job.config!=TreeFellerCore.config||!original.toolUnchanged())break;
                }
            }
            catch(RuntimeException ex){failure("Cross-region felling failed: ",ex);}
            finally{
                try{if(!job.sourceHandled)original.refused();}
                finally{job.sourceHandled=true;job.toolApplied=true;pending.remove(player);job.planning=false;job.memo.clear();}
            }
        });},() -> job.submit(() -> {try{original.refused();}finally{pending.remove(player);}}));
    }
    /** Vanilla already charged an initiating root that is outside the selected fell. */
    public static void preserveVanillaToolChange(IItemConnector item){
        Job job=current();
        if(job==null||job.original==null||job.toolApplied||job.sourceSelected||item.getCount()<=0)return;
        IItemConnector before=job.original.tool(),after=job.original.afterTool();
        int maximum=before.getMaxDurability();
        if(maximum<=0)return;
        long initial=(long)Math.max(0,before.getCount()-1)*maximum+before.getCurrentDurability();
        long remaining=after.getCount()<=0||after.getMaxDurability()<=0?0:(long)Math.max(0,after.getCount()-1)*maximum+after.getCurrentDurability();
        int damage=(int)Math.max(0,Math.min(Integer.MAX_VALUE,initial-remaining));
        while(damage>=item.getCurrentDurability()&&item.getCount()>0){damage-=item.getCurrentDurability();item.setCount(item.getCount()-1);if(item.getCount()>0)item.setDamage(0);}
        if(item.getCount()>0)item.setDamage(item.getMaxDurability()-item.getCurrentDurability()+damage);
    }
    public static final class Job{
        public final IPlayerConnector player;
        public final IWorldConnector world;
        public final TreeFellerConfiguration config=TreeFellerCore.config;
        private final long generation=epoch;
        public boolean valid(){return accepting&&generation==epoch;}
        public long origin;
        public OriginalBreak original;
        public boolean sourceHandled,toolApplied,sourceSelected=true;
        public boolean planning=true,snapshotReads;
        public boolean retryPlanning;
        private final Map<Object,Map<Object,Object>> memo=new IdentityHashMap<>();
        private final List<BooleanSupplier> validations=new ArrayList<>();
        private final ArrayDeque<Runnable> actions=new ArrayDeque<>();
        private boolean running;
        private int scheduled;
        Job(IPlayerConnector player,IWorldConnector world){this.player=player;this.world=world;}
        public void submit(Runnable action){
            if(!valid())return;
            synchronized(actions){actions.add(action);if(running)return;running=true;runningJobs.add(this);}
            boolean submitted=execute(() -> {
                while(true){
                    Runnable next;
                    synchronized(actions){next=actions.poll();if(next==null){running=false;if(scheduled==0)runningJobs.remove(this);return;}}
                    if(!valid())continue;
                    current.set(this);planning=true;
                    try{next.run();}catch(Throwable ex){failure("Deferred region work failed: ",ex);}
                    finally{memo.clear();validations.clear();current.remove();}
                }
            });
            if(!submitted)synchronized(actions){actions.clear();running=false;runningJobs.remove(this);}
        }
        @SuppressWarnings("unchecked") public <T> T memo(Object owner,Object key,Supplier<T> read){
            Map<Object,Object> values=memo.computeIfAbsent(owner,k -> new HashMap<>());
            if(!values.containsKey(key))values.put(key,read.get());
            return (T)values.get(key);
        }
        public void invalidate(Object owner){memo.remove(owner);}
        public void beginPlan(){planning=true;retryPlanning=false;memo.clear();validations.clear();}
        public void validateWith(BooleanSupplier validation){validations.add(validation);}
        public boolean commit(){
            if(!planning)return true;
            if(config!=TreeFellerCore.config)return false;
            for(BooleanSupplier validation : validations)if(!validation.getAsBoolean()){retryPlanning=true;return false;}
            if(original!=null&&!toolApplied&&!original.toolUnchanged())return false;
            planning=false;memo.clear();validations.clear();return true;
        }
    }
}
