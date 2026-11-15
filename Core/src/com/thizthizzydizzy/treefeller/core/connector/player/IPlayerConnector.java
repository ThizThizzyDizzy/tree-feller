package com.thizthizzydizzy.treefeller.core.connector.player;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import java.util.function.Supplier;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import java.util.Collection;
public interface IPlayerConnector{
    /** Run on the thread owning this entity. */
    default void schedule(int delay, Runnable action){TreeFellerCore.connector.schedule(delay,action);}

    default <T> T call(Supplier<T> action){return action.get();}
    default void schedule(int delay,Runnable action,Runnable retired){schedule(delay,action);}
    default boolean ownsThread(){return canAccess();}
    default boolean canAccess(){return true;}
    /** Execute immediately when already owned, otherwise hand off to the entity scheduler. */
    default void execute(Runnable action){if(canAccess())action.run();else schedule(1,action);}

    FallVector position();

    int inventorySize();
    IItemConnector inventoryItem(int slot);
    void setInventoryItem(int slot, IItemConnector item);

    public void setTool(IItemConnector item);
    /** Returns items that did not fit in the inventory. */
    public Collection<IItemConnector> giveItems(IItemConnector item);
    public void setFoodLevel(int food);
    public void setSaturationLevel(float saturation);
    public float getExhaustion();
    public void setExhaustion(float exhaustion);
    public void setHealth(float health);
    public float getMaxHealth();
    public void damage(float damage);
    public boolean hasPermission(String permission);
    public float getFoodLevel();
    public float getSaturationLevel();
    public float getHealth();
    public PlayerGameMode getGameMode();
    public boolean isSneaking();
    public IItemConnector getTool();
    public void sendMessage(String message);
    public void sendActionbar(String message);
    public String getPlayerName();
    /** Draw a semantic client-only world marker; material is an optional platform hint. */
    public void debugOverlay(com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector world, long pos,
            com.thizthizzydizzy.treefeller.core.debug.OverlayMark mark, String material);
    /** Restore the current real world state at a displayed position. */
    public void debugRestore(com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector world, long pos);
}
