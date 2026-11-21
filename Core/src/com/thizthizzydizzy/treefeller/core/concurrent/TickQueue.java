package com.thizthizzydizzy.treefeller.core.concurrent;
import java.util.PriorityQueue;
import java.util.function.Consumer;
/** Tick-based FIFO ordering for platforms whose native task ordering is unspecified. */
public final class TickQueue{
    private final PriorityQueue<Entry> pending=new PriorityQueue<>();
    private final Consumer<Throwable> failure;
    private long tick,sequence;
    private boolean closed;
    public TickQueue(Consumer<Throwable> failure){this.failure=failure;}
    public synchronized void schedule(int delay,Runnable action){
        if(!closed)pending.add(new Entry(tick+Math.max(1,delay),sequence++,action));
    }
    public void tick(){
        synchronized(this){if(closed)return;tick++;}
        while(true){
            Entry next;
            synchronized(this){if(closed||pending.isEmpty()||pending.peek().tick>tick)return;next=pending.remove();}
            try{next.action.run();}catch(Throwable ex){failure.accept(ex);}
        }
    }
    public synchronized void close(){closed=true;pending.clear();}
    private static final class Entry implements Comparable<Entry>{
        final long tick,sequence;final Runnable action;
        Entry(long tick,long sequence,Runnable action){this.tick=tick;this.sequence=sequence;this.action=action;}
        @Override public int compareTo(Entry other){int time=Long.compare(tick,other.tick);return time!=0?time:Long.compare(sequence,other.sequence);}
    }
}
