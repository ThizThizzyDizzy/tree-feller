package com.thizthizzydizzy.treefeller.core.event;
import com.thizthizzydizzy.treefeller.core.debug.TreeFellerDebugger;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
public class TreeFellerEvents{
    private static final AtomicLong failureCount=new AtomicLong();
    private static volatile Throwable lastFailure;
    public static long failureCount(){return failureCount.get();}
    public static Throwable lastFailure(){return lastFailure;}
    private static final HashMap<Class<? extends TreeFellerEvent>, List<EventListener>> eventListeners = new HashMap<>();
    public static <T extends TreeFellerEvent> void on(Class<T> eventClass, EventListener<T> eventHandler){
        eventListeners.computeIfAbsent(eventClass, k -> new ArrayList<>()).add(eventHandler);
    }
    public static void fireEvent(TreeFellerEvent event){
        List<EventListener> listeners = eventListeners.get(event.getClass());
        if(listeners==null)return; // nobody was listening, sorry :(
        for(EventListener listener : listeners){
            try{
                listener.onEvent(event);
            }catch(Throwable t){
                lastFailure=t;failureCount.incrementAndGet();
                StringWriter trace=new StringWriter();
                t.printStackTrace(new PrintWriter(trace));
                TreeFellerCore.connector.log("Event listener failed for "+event.getClass().getSimpleName()+": "+trace);
                TreeFellerDebugger.begin(TreeFellerDebugger.ADMIN_BROADCAST, event, listener, t);
            }
        }
    }
}
