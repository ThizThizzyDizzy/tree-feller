package com.thizthizzydizzy.treefeller.core.connector.world;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
/** Native entity operations only. Core decides what happens on impact. */
public interface FallingBlockHandle{
    /** Run on the thread owning this entity. */
    default void schedule(int delay, Runnable action){TreeFellerCore.connector.schedule(delay,action);}

    /** Retirement must be delivered on a world-owning thread without touching the retired entity. */
    default void schedule(int delay,Runnable action,Runnable retired){schedule(delay,action);}
    boolean alive();
    FallVector position();
    FallVector velocity();
    /** Disable gravity and clear motion before holding at an exact render position. */
    void hold(FallVector position);
    void release(FallVector velocity);
    /** Reset native expiry while Core is deliberately holding the entity. */
    void keepAlive();
    void remove();
    void damageOverlappingEntities(float damage);
}
