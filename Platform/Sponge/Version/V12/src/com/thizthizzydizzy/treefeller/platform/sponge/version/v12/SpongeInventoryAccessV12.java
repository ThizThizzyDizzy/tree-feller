package com.thizthizzydizzy.treefeller.platform.sponge.version.v12;
import org.spongepowered.api.item.inventory.ItemStackSnapshot;
import java.util.ArrayList;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeInventoryAccess;
import java.util.List;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.Slot;
public final class SpongeInventoryAccessV12 implements SpongeInventoryAccess{
    @Override public ItemStackSnapshot snapshot(ItemStack item){return item.asImmutable();}
    @Override public ItemStack mutable(ItemStackSnapshot item){return item.asMutableCopy();}
    @Override public void set(Inventory inventory,int slot,ItemStack item){inventory.set(slot,item);}
    @Override public void set(Slot slot,ItemStack item){slot.set(item);}
    @Override public List<ItemStack> give(Inventory inventory,ItemStack item){List<ItemStack> result=new ArrayList<>();inventory.offer(item).rejectedItems().forEach(value -> result.add(value.asMutableCopy()));return result;}
}
