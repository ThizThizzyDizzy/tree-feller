package com.thizthizzydizzy.treefeller.platform.sponge.version.v9;
import java.util.function.Function;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
public final class SpongeActionbarV9 implements Function<Object,String>{
    @Override public String apply(Object packet){return ((ClientboundSetActionBarTextPacket)packet).getText().getString();}
}
