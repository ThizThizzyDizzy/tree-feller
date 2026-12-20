package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.item.ItemStack;
public class SrgFlattenedItemConnector implements IItemConnector{
    final ItemStack stack;
    public SrgFlattenedItemConnector(ItemStack stack){
        this.stack = stack==null ? ItemStack.field_190927_a : stack;
    }
    public int enchantment(String name){
        return SrgFlattenedVersions.nbt.enchantmentLevel(SrgFlattenedBackend.instance.server, stack, name);
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        return new SrgFlattenedItemConnector(SrgFlattenedVersions.nbt.copyForDrops(SrgFlattenedBackend.instance.server, stack, fortune, silkTouch));
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        SrgFlattenedItemDefinition target = (SrgFlattenedItemDefinition)definition;
        MinecraftServer server = SrgFlattenedBackend.instance.server;
        ItemStack converted;
        if(target.material==null){
            converted = stack.func_77946_l();
        }else{
            CompoundNBT tag = SrgFlattenedVersions.nbt.fromBytes(SrgFlattenedVersions.nbt.writeItem(server, stack));
            tag.func_74778_a("id", SrgFlattenedMaterials.name(SrgFlattenedMaterials.itemType(target.material)));
            converted = SrgFlattenedVersions.nbt.readItem(server, SrgFlattenedNbtOpsV1_16.toBytes(tag));
        }
        converted.func_190920_e(stack.func_190916_E());
        if(target.appliesNbt(SrgFlattenedVersions.nbt)){
            byte[] merged = target.mergeItemNbt(SrgFlattenedVersions.nbt, SrgFlattenedVersions.nbt.writeItem(server, converted), SrgFlattenedVersions.nbt.itemDataKey());
            converted = SrgFlattenedVersions.nbt.readItem(server, merged);
        }
        return new SrgFlattenedItemConnector(converted);
    }
    @Override public void setCount(int count){stack.func_190920_e(count);}
    @Override public void setDamage(int damage){stack.func_196085_b(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.func_190926_b() : ((SrgFlattenedItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return SrgFlattenedMaterials.name(stack.func_77973_b());}
    @Override public int getMaxDurability(){return stack.func_77958_k();}
    @Override public int getCurrentDurability(){
        int max = stack.func_77958_k();
        return max<=0 ? 0 : Math.max(0, max - stack.func_77952_i());
    }
    @Override public int getCount(){return stack.func_190916_E();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return SrgFlattenedVersions.nbt.isUnbreakable(SrgFlattenedBackend.instance.server, stack);}
}
