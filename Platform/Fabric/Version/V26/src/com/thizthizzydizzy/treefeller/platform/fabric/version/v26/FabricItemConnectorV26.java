package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
public class FabricItemConnectorV26 implements IItemConnector{
    final ItemStack stack;
    public FabricItemConnectorV26(ItemStack stack){
        this.stack = stack==null ? ItemStack.EMPTY : stack;
    }
    public int enchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))id = "unbreaking";
        if(id.equals("loot_bonus_blocks"))id = "fortune";
        ItemEnchantments enchantments = stack.getEnchantments();
        for(Holder<Enchantment> holder : enchantments.keySet()){
            String key = holder.unwrapKey().map(k -> k.identifier().toString()).orElse("");
            if(key.replace("minecraft:", "").equals(id))return enchantments.getLevel(holder);
        }
        return 0;
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        ItemStack copy = stack.copy();
        ItemEnchantments current = copy.getEnchantments();
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
        mutable.removeIf(holder -> {
            String key = holder.unwrapKey().map(k -> k.identifier().toString()).orElse("");
            return (!fortune && key.equals("minecraft:fortune")) || (!silkTouch && key.equals("minecraft:silk_touch"));
        });
        copy.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        return new FabricItemConnectorV26(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        FabricItemDefinitionV26 target = (FabricItemDefinitionV26)definition;
        ItemStack converted = target.material==null ? stack.copy() : FabricNbtV26.withMaterial(stack, FabricMaterialsV26.item(target.material));
        converted.setCount(stack.getCount());
        if(target.appliesNbt(FabricNbtV26.INSTANCE)){
            converted = FabricNbtV26.item(converted, target.mergeItemNbt(FabricNbtV26.INSTANCE, FabricNbtV26.item(converted), "components"));
        }
        return new FabricItemConnectorV26(converted);
    }
    @Override public void setCount(int count){stack.setCount(count);}
    @Override public void setDamage(int damage){stack.setDamageValue(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.isEmpty() : ((FabricItemDefinitionV26)definition).matches(stack);
    }
    @Override public Object getItemId(){return FabricMaterialsV26.name(stack.getItem());}
    @Override public int getMaxDurability(){return stack.getMaxDamage();}
    @Override public int getCurrentDurability(){
        int max = stack.getMaxDamage();
        return max<=0 ? 0 : Math.max(0, max - stack.getDamageValue());
    }
    @Override public int getCount(){return stack.getCount();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return stack.has(DataComponents.UNBREAKABLE);}
}
