package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.item.inventory.ItemStackSnapshot;
import java.util.List;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.Slot;
/** Sponge API 12 changed inventory method parameters to ItemStackLike. */
public interface SpongeInventoryAccess{
    ItemStackSnapshot snapshot(ItemStack item);
    ItemStack mutable(ItemStackSnapshot item);
    void set(Inventory inventory,int slot,ItemStack item);
    void set(Slot slot,ItemStack item);
    List<ItemStack> give(Inventory inventory,ItemStack item);
}
