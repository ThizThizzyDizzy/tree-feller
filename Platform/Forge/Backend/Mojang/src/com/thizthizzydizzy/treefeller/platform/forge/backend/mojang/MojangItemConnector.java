package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
public class MojangItemConnector implements IItemConnector{
    final ItemStack stack;
    public MojangItemConnector(ItemStack stack){
        this.stack = stack==null ? ItemStack.EMPTY : stack;
    }
    public int enchantment(String name){
        return MojangVersions.nbt.enchantmentLevel(MojangBackend.instance.server, stack, name);
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        return new MojangItemConnector(MojangVersions.nbt.copyForDrops(MojangBackend.instance.server, stack, fortune, silkTouch));
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        MojangItemDefinition target = (MojangItemDefinition)definition;
        MinecraftServer server = MojangBackend.instance.server;
        ItemStack converted;
        if(target.material==null){
            converted = stack.copy();
        }else{
            CompoundTag tag = MojangVersions.nbt.fromBytes(MojangVersions.nbt.writeItem(server, stack));
            tag.putString("id", MojangMaterials.name(MojangMaterials.itemType(target.material)));
            converted = MojangVersions.nbt.readItem(server, MojangNbtOpsV1_20_2.toBytes(tag));
        }
        converted.setCount(stack.getCount());
        if(target.appliesNbt(MojangVersions.nbt)){
            byte[] merged = target.mergeItemNbt(MojangVersions.nbt, MojangVersions.nbt.writeItem(server, converted), MojangVersions.nbt.itemDataKey());
            converted = MojangVersions.nbt.readItem(server, merged);
        }
        return new MojangItemConnector(converted);
    }
    @Override public void setCount(int count){stack.setCount(count);}
    @Override public void setDamage(int damage){stack.setDamageValue(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.isEmpty() : ((MojangItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return MojangMaterials.name(stack.getItem());}
    @Override public int getMaxDurability(){return stack.getMaxDamage();}
    @Override public int getCurrentDurability(){
        int max = stack.getMaxDamage();
        return max<=0 ? 0 : Math.max(0, max - stack.getDamageValue());
    }
    @Override public int getCount(){return stack.getCount();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return MojangVersions.nbt.isUnbreakable(MojangBackend.instance.server, stack);}
}
