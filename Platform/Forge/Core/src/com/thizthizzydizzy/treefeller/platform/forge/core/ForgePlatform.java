package com.thizthizzydizzy.treefeller.platform.forge.core;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
public interface ForgePlatform{
    interface BlockBreakListener{
        boolean allow(Object level, Object player, Object pos, Object state);
    }
    String MOD_ID = "treefeller";
    String minecraftVersion();
    boolean isNeoForge();
    Path configPath();
    boolean isModLoaded(String modId);
    void onRegisterCommands(Consumer<Object> listener);
    void onServerStarting(Consumer<Object> listener);
    void onServerStarted(Consumer<Object> listener);
    void onServerStopping(Consumer<Object> listener);
    void onServerTickEnd(Consumer<Object> listener);
    void onPlayerLogout(Consumer<Object> listener);
    void onServerChat(BiFunction<Object, String, Boolean> listener);
    void onEntityJoinLevel(BiConsumer<Object, Object> listener);
    void onBlockBreak(BlockBreakListener listener);
    boolean fireBlockBreakEvent(Object level, Object player, Object pos, Object state);
}
