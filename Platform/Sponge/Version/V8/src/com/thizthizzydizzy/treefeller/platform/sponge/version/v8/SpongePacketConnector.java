package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import io.netty.channel.Channel;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
public interface SpongePacketConnector{
    Iterable<?> unpack(Object packets);
    Channel channel(ServerPlayer player);
    void observe(Object packet,SpongePacketObserver observer);
}
