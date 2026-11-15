package com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r1;
import io.netty.channel.Channel;
import java.util.function.Function;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.v1_21_R1.entity.CraftPlayer;
/** Folia keeps play connections in their owning region rather than the server connection list. */
public final class FoliaChannelConnectorV1_21_R1 implements Function<Player,Channel>{
    @Override public Channel apply(Player player){return ((CraftPlayer)player).getHandle().c.e.n;}
}
