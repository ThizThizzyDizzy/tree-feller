package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19;
import com.mojang.brigadier.CommandDispatcher;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryHooksV1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.class_2168;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
public class IntermediaryHooksV1_19 extends IntermediaryHooksV1_14{
    @Override public void registerCommands(Consumer<CommandDispatcher<class_2168>> registrar){
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registrar.accept(dispatcher));
    }
    @Override protected void registerBlockBreak(BlockBreakCallback onBreak){
        class_2960 phase = IntermediaryVersions.registries.id("treefeller:felling");
        PlayerBlockBreakEvents.BEFORE.addPhaseOrdering(Event.DEFAULT_PHASE, phase);
        PlayerBlockBreakEvents.BEFORE.register(phase, (world, player, pos, state, blockEntity) -> {
            if(!(world instanceof class_3218) || !(player instanceof class_3222))return true;
            return onBreak.beforeBreak((class_3218)world, (class_3222)player, pos, state);
        });
    }
}
