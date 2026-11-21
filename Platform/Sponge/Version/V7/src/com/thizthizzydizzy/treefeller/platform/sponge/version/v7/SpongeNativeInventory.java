package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.common.item.inventory.util.ItemStackUtil;
/** Preserve intentionally stacked tools rather than applying normal slot limits. */
final class SpongeNativeInventory{
    static void tool(Player player,ItemStack item){((EntityLivingBase)player).func_184611_a(EnumHand.MAIN_HAND,ItemStackUtil.toNative(item.copy()));}
}
