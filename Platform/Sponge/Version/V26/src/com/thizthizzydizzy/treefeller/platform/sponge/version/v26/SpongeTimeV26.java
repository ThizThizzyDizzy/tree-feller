package com.thizthizzydizzy.treefeller.platform.sponge.version.v26;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeTime;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.ClockState;
import net.minecraft.world.clock.WorldClock;
import org.spongepowered.api.world.server.ServerWorld;
public final class SpongeTimeV26 implements SpongeTime{
    private Holder<WorldClock> clock(ServerWorld world){return ((ServerLevel)world).dimensionType().defaultClock().orElseThrow(() -> new IllegalStateException("Dimension has no day clock"));}
    @Override public long time(ServerWorld world){return ((ServerLevel)world).getDefaultClockTime();}
    @Override public void time(ServerWorld world,long ticks){((ServerLevel)world).clockManager().setTotalTicks(clock(world),ticks);}
    @Override public boolean cycling(ServerWorld world){ClockState state=((ServerLevel)world).clockManager().packState().clocks().get(clock(world));return state==null||!state.paused();}
    @Override public void cycling(ServerWorld world,boolean enabled){((ServerLevel)world).clockManager().setPaused(clock(world),!enabled);}
}
