package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.item.inventory.ItemStack;
/** Preserve intentionally stacked tools rather than applying normal slot limits. */
final class SpongeNativeInventory{
    static void close(ServerPlayer player){((net.minecraft.server.level.ServerPlayer)player).closeContainer();}
    static boolean isViewingInventory(ServerPlayer player){
        net.minecraft.server.level.ServerPlayer nativePlayer = (net.minecraft.server.level.ServerPlayer)player;
        return nativePlayer.containerMenu!=nativePlayer.inventoryMenu;
    }
    static void tool(ServerPlayer player,ItemStack item){((LivingEntity)player).setItemInHand(InteractionHand.MAIN_HAND,(net.minecraft.world.item.ItemStack)(Object)item.copy());}
}
