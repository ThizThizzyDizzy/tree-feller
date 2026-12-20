package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.item.ItemStack;
public class Forge113ItemConnector implements IItemConnector{
    final ItemStack stack;
    public Forge113ItemConnector(ItemStack stack){
        this.stack = stack==null ? ItemStack.field_190927_a : stack;
    }
    public int enchantment(String name){
        return Forge113Nbt.INSTANCE.enchantmentLevel(Forge113Backend.instance.server, stack, name);
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        return new Forge113ItemConnector(Forge113Nbt.INSTANCE.copyForDrops(Forge113Backend.instance.server, stack, fortune, silkTouch));
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        Forge113ItemDefinition target = (Forge113ItemDefinition)definition;
        MinecraftServer server = Forge113Backend.instance.server;
        ItemStack converted;
        if(target.material==null){
            converted = stack.func_77946_l();
        }else{
            NBTTagCompound tag = Forge113Nbt.INSTANCE.fromBytes(Forge113Nbt.INSTANCE.writeItem(server, stack));
            tag.func_74778_a("id", Forge113Materials.name(Forge113Materials.itemType(target.material)));
            converted = Forge113Nbt.INSTANCE.readItem(server, Forge113Nbt.toBytes(tag));
        }
        converted.func_190920_e(stack.func_190916_E());
        if(target.appliesNbt(Forge113Nbt.INSTANCE)){
            byte[] merged = target.mergeItemNbt(Forge113Nbt.INSTANCE, Forge113Nbt.INSTANCE.writeItem(server, converted), Forge113Nbt.INSTANCE.itemDataKey());
            converted = Forge113Nbt.INSTANCE.readItem(server, merged);
        }
        return new Forge113ItemConnector(converted);
    }
    @Override public void setCount(int count){stack.func_190920_e(count);}
    @Override public void setDamage(int damage){stack.func_196085_b(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.func_190926_b() : ((Forge113ItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return Forge113Materials.name(stack.func_77973_b());}
    @Override public int getMaxDurability(){return stack.func_77958_k();}
    @Override public int getCurrentDurability(){
        int max = stack.func_77958_k();
        return max<=0 ? 0 : Math.max(0, max - stack.func_77952_i());
    }
    @Override public int getCount(){return stack.func_190916_E();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return Forge113Nbt.INSTANCE.isUnbreakable(Forge113Backend.instance.server, stack);}
}
