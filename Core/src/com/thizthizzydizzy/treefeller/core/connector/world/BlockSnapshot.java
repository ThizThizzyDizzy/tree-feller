package com.thizthizzydizzy.treefeller.core.connector.world;
/** Immutable platform block data, kept opaque to Core. */
public interface BlockSnapshot{
    default boolean matches(BlockSnapshot actual){return equals(actual);}
    BlockAxis axis();
    BlockSnapshot withAxis(BlockAxis axis);
}
