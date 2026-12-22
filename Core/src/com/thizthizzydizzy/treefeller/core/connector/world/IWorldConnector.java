package com.thizthizzydizzy.treefeller.core.connector.world;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
public interface IWorldConnector{
    /** Run on the thread owning this location. */
    default void schedule(long pos, int delay, Runnable action){TreeFellerCore.connector.schedule(delay,action);}

    /** Whether this thread can safely read and mutate the block without loading another region. */
    default boolean canAccess(long pos){return true;}

    default void execute(long pos,Runnable action){if(canAccess(pos))action.run();else schedule(pos,1,action);}

    default <T> T call(long pos,java.util.function.Supplier<T> action){return action.get();}
    default void coordinate(IPlayerConnector player,Runnable action){action.run();}
    /** Scans may cross independently owned regions and must start on a coordinator. */
    default boolean requiresCoordination(){return false;}

    /** Resolve native effect data before any tool or tree is changed. */
    java.util.function.LongConsumer prepareEffect(com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration effect);
    String material(long pos);
    BlockSnapshot snapshot(long pos);
    void setBlock(long pos, BlockSnapshot data);
    boolean isAir(long pos);
    boolean isPassable(long pos);
    int minHeight();
    int maxHeight();
    default FallingBlockHandle spawnFallingBlock(long pos,BlockSnapshot data,FallVector velocity,BiConsumer<Long,Float> impact,LongConsumer failed){
        return spawnFallingBlock(pos,null,data,velocity,impact,failed);
    }
    /** A null feet height uses the platform's ordinary spawn position for the source block. */
    FallingBlockHandle spawnFallingBlock(long pos,Double feetY,BlockSnapshot data,
            FallVector velocity,BiConsumer<Long,Float> impact,LongConsumer failed);

    /** Player harvest drops, including the native harvest requirements for the supplied tool. */
    public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player);
    public void removeBlock(long pos);
    default boolean isUnchanged(long pos,BlockSnapshot expected){return true;}
    default boolean removeBlock(long pos,BlockSnapshot expected){removeBlock(pos);return true;}
    public void setBlock(long pos, IBlockDefinition definition);
    public void dropItem(long pos, IItemConnector item);
    void dropItem(long pos, IItemConnector item, IPlayerConnector player);
    /** Dispatch a native synthetic break event, returning false when cancelled. */
    boolean sendBlockBreakEvent(long pos, IPlayerConnector player);
    public float getDayTime();
    public float getMoonPhase();
    public String getDimension();
    public String getBiome(long pos);
    public boolean matches(long pos, IBlockDefinition block);
    public BlockAxis getBlockAxis(long pos);
    public int getLeafDistance(long pos);
}
