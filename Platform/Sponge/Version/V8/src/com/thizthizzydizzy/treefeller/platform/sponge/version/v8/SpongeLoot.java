package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import java.util.List;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.world.server.ServerWorld;
public interface SpongeLoot{
    List<IItemConnector> drops(ServerWorld world,long position,ItemStack tool,ServerPlayer player);
}
