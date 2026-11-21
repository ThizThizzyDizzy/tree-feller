package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.item.inventory.ItemStackSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.Slot;
public final class SpongeInventoryAccessV8 implements SpongeInventoryAccess{
    @Override public ItemStackSnapshot snapshot(ItemStack item){return item.createSnapshot();}
    @Override public ItemStack mutable(ItemStackSnapshot item){return item.createStack();}
    @Override public void set(Inventory inventory,int slot,ItemStack item){inventory.set(slot,item);}
    @Override public void set(Slot slot,ItemStack item){slot.set(item);}
    @Override public List<ItemStack> give(Inventory inventory,ItemStack item){List<ItemStack> result=new ArrayList<>();inventory.offer(item).rejectedItems().forEach(value -> result.add(value.createStack()));return result;}
}
