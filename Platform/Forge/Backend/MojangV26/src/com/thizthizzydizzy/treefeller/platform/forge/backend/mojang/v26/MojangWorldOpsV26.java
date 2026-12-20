package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v26;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11.MojangWorldOpsV1_21_11;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.ClockState;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class MojangWorldOpsV26 extends MojangWorldOpsV1_21_11{
    private static Holder<WorldClock> clock(ServerLevel level){
        return level.dimensionType().defaultClock().orElseThrow(() -> new IllegalStateException("Dimension has no day clock"));
    }
    @Override @SuppressWarnings("unchecked")
    public ParticleOptions itemParticle(ParticleType<?> type, ItemStack stack){
        return new ItemParticleOption((ParticleType<ItemParticleOption>)type, stack.getItem());
    }
    @Override public List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity be, ServerPlayer player, ItemStack tool){
        return Block.getDrops(state, level, pos, be, player, (ItemInstance)(Object)tool);
    }
    @Override public boolean getDaylightCycle(ServerLevel level){
        ClockState state = level.clockManager().packState().clocks().get(clock(level));
        return state==null || !state.paused();
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerLevel level, boolean value){
        level.clockManager().setPaused(clock(level), !value);
    }
    @Override public void clearWeather(ServerLevel level){
        level.resetWeatherCycle();
    }
    @Override public void setTimeOfDay(ServerLevel level, long ticks){
        level.clockManager().setTotalTicks(clock(level), ticks);
    }
    @Override public long getTimeOfDay(ServerLevel level){
        return level.getDefaultClockTime();
    }
}
