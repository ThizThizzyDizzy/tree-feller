package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.mojang.brigadier.CommandDispatcher;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.class_1542;
import net.minecraft.class_2168;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
public interface IntermediaryHooks{
    interface BlockBreakCallback{
        boolean beforeBreak(class_3218 world, class_3222 player, class_2338 pos, class_2680 state);
    }
    void registerCommands(Consumer<CommandDispatcher<class_2168>> registrar);
    void registerChat(BiPredicate<class_3222, String> allowChat);
    void registerLifecycle(
            Consumer<MinecraftServer> onStarting,
            Consumer<MinecraftServer> onStarted,
            Consumer<MinecraftServer> onStopping,
            Consumer<MinecraftServer> onEndTick,
            Consumer<class_3222> onDisconnect,
            BiConsumer<class_3218, class_1542> onItemLoad,
            BlockBreakCallback onBreak);
    boolean fireBlockBreakEvent(class_3218 world, class_3222 player, class_2338 pos, class_2680 state, class_2586 blockEntity);
}
