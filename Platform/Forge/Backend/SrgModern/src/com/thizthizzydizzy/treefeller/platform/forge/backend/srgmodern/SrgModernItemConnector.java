package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
public class SrgModernItemConnector implements IItemConnector{
    final ItemStack stack;
    public SrgModernItemConnector(ItemStack stack){
        this.stack = stack==null ? ItemStack.f_41583_ : stack;
    }
    public int enchantment(String name){
        return SrgModernVersions.nbt.enchantmentLevel(SrgModernBackend.instance.server, stack, name);
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        return new SrgModernItemConnector(SrgModernVersions.nbt.copyForDrops(SrgModernBackend.instance.server, stack, fortune, silkTouch));
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        SrgModernItemDefinition target = (SrgModernItemDefinition)definition;
        MinecraftServer server = SrgModernBackend.instance.server;
        ItemStack converted;
        if(target.material==null){
            converted = stack.m_41777_();
        }else{
            CompoundTag tag = SrgModernVersions.nbt.fromBytes(SrgModernVersions.nbt.writeItem(server, stack));
            tag.m_128359_("id", SrgModernMaterials.name(SrgModernMaterials.itemType(target.material)));
            converted = SrgModernVersions.nbt.readItem(server, SrgModernNbtOpsV1_20_2.toBytes(tag));
        }
        converted.m_41764_(stack.m_41613_());
        if(target.appliesNbt(SrgModernVersions.nbt)){
            byte[] merged = target.mergeItemNbt(SrgModernVersions.nbt, SrgModernVersions.nbt.writeItem(server, converted), SrgModernVersions.nbt.itemDataKey());
            converted = SrgModernVersions.nbt.readItem(server, merged);
        }
        return new SrgModernItemConnector(converted);
    }
    @Override public void setCount(int count){stack.m_41764_(count);}
    @Override public void setDamage(int damage){stack.m_41721_(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.m_41619_() : ((SrgModernItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return SrgModernMaterials.name(stack.m_41720_());}
    @Override public int getMaxDurability(){return stack.m_41776_();}
    @Override public int getCurrentDurability(){
        int max = stack.m_41776_();
        return max<=0 ? 0 : Math.max(0, max - stack.m_41773_());
    }
    @Override public int getCount(){return stack.m_41613_();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return SrgModernVersions.nbt.isUnbreakable(SrgModernBackend.instance.server, stack);}
}
