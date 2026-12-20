package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.mojang.brigadier.CommandDispatcher;
import java.lang.reflect.Field;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.server.ServerStartCallback;
import net.fabricmc.fabric.api.event.server.ServerStopCallback;
import net.fabricmc.fabric.api.event.server.ServerTickCallback;
import net.fabricmc.fabric.api.registry.CommandRegistry;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2168;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2694;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3225;
import net.minecraft.server.MinecraftServer;
final class LegacyFabricApiHooksV1_14{
    private static final Field INTERACTION_MANAGER_FIELD = IntermediaryPlayerOpsV1_14.declaredField(class_3222.class, "field_13974");
    private LegacyFabricApiHooksV1_14(){}
    static void registerCommandsV0(Consumer<CommandDispatcher<class_2168>> registrar){
        CommandRegistry.INSTANCE.register(false, registrar::accept);
    }
    static void registerLifecycleV0(
            Consumer<MinecraftServer> onStarting,
            Consumer<MinecraftServer> onStarted,
            Consumer<MinecraftServer> onStopping,
            Consumer<MinecraftServer> onEndTick){
        onStarting.accept(null);
        ServerStartCallback.EVENT.register(onStarted::accept);
        ServerStopCallback.EVENT.register(onStopping::accept);
        ServerTickCallback.EVENT.register(onEndTick::accept);
    }
    static void ensureInteractionHook(class_3222 player, IntermediaryHooks.BlockBreakCallback onBreak){
        if(INTERACTION_MANAGER_FIELD==null || player.field_13974 instanceof TreeFellerInteractionManager)return;
        class_3225 old = player.field_13974;
        TreeFellerInteractionManager wrapped = new TreeFellerInteractionManager(old.field_14007, player, onBreak);
        try{INTERACTION_MANAGER_FIELD.set(player, wrapped);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
        IntermediaryVersions.player.setGameMode(player, old.method_14257());
    }
    private static final class TreeFellerInteractionManager extends class_3225{
        private final IntermediaryHooks.BlockBreakCallback onBreak;
        TreeFellerInteractionManager(class_3218 world, class_3222 player, IntermediaryHooks.BlockBreakCallback onBreak){
            super(world);
            this.field_14008 = player;
            this.onBreak = onBreak;
        }
        @Override public boolean method_14266(class_2338 pos){
            class_3218 world = this.field_14007;
            class_3222 player = this.field_14008;
            if(world==null || player==null)return super.method_14266(pos);
            class_2680 state = world.method_8320(pos);
            if(!player.method_6047().method_7909().method_7885(state, world, pos, player))return false;
            if(isBlockBreakingRestricted(world, player, pos, this.method_14257()))return false;
            if(!onBreak.beforeBreak(world, player, pos, state))return false;
            return super.method_14266(pos);
        }
        private static boolean isBlockBreakingRestricted(class_3218 world, class_3222 player, class_2338 pos, class_1934 mode){
            if(IntermediaryVersions.atLeast("1.14.4"))return player.method_21701(world, pos, mode);
            if(!mode.method_8387())return false;
            if(mode==class_1934.field_9219)return true;
            if(player.method_7294())return false;
            class_1799 stack = player.method_6047();
            return stack.method_7960() || !stack.method_7940(world.method_8514(), new class_2694(world, pos, false));
        }
    }
}
