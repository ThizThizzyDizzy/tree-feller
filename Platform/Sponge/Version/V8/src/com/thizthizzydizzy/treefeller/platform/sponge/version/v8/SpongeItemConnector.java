package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.util.Locale;
import org.spongepowered.api.registry.RegistryTypes;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.inventory.ItemStack;
public class SpongeItemConnector implements IItemConnector{
    final ItemStack stack;
    public SpongeItemConnector(ItemStack stack){this.stack=stack;}
    public int enchantment(String name){
        String id=name.toLowerCase(Locale.ROOT).replace("minecraft:","");
        if(id.equals("durability"))id="unbreaking";
        if(id.equals("loot_bonus_blocks"))id="fortune";
        for(Enchantment e:stack.get(Keys.APPLIED_ENCHANTMENTS).orElse(Collections.emptyList()))if(RegistryTypes.ENCHANTMENT_TYPE.get().valueKey(e.type()).formatted().replace("minecraft:","").equals(id))return e.level();
        return 0;
    }
    @Override public IItemConnector copyForDrops(boolean fortune,boolean silkTouch){
        ItemStack copy=stack.copy();List<Enchantment> enchantments=new ArrayList<>(copy.get(Keys.APPLIED_ENCHANTMENTS).orElse(Collections.emptyList()));
        enchantments.removeIf(e -> (!fortune&&RegistryTypes.ENCHANTMENT_TYPE.get().valueKey(e.type()).formatted().equals("minecraft:fortune"))||(!silkTouch&&RegistryTypes.ENCHANTMENT_TYPE.get().valueKey(e.type()).formatted().equals("minecraft:silk_touch")));
        copy.offer(Keys.APPLIED_ENCHANTMENTS,enchantments);return new SpongeItemConnector(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        SpongeItemDefinition target=(SpongeItemDefinition)definition;
        ItemStack converted=target.material==null?stack.copy():SpongeNbt.withMaterial(stack,SpongeMaterials.item(target.material));
        converted.setQuantity(stack.quantity());
        if(target.appliesNbt(SpongeNbt.INSTANCE))converted=SpongeNbt.item(converted,target.mergeItemNbt(SpongeNbt.INSTANCE,SpongeNbt.item(converted),SpongeNbt.itemDataKey()));
        return new SpongeItemConnector(converted);
    }
    @Override public void setCount(int count){stack.setQuantity(count);}
    @Override public void setDamage(int damage){stack.offer(Keys.ITEM_DURABILITY,Math.max(0,getMaxDurability()-damage));}
    @Override public boolean matches(IItemDefinition definition){return definition==null?stack.isEmpty():((SpongeItemDefinition)definition).matches(stack);}
    @Override public Object getItemId(){return RegistryTypes.ITEM_TYPE.get().valueKey(stack.type()).formatted();}
    @Override public int getMaxDurability(){return stack.get(Keys.MAX_DURABILITY).orElse(0);}
    @Override public int getCurrentDurability(){return stack.get(Keys.ITEM_DURABILITY).orElse(0);}
    @Override public int getCount(){return stack.quantity();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return stack.get(Keys.IS_UNBREAKABLE).orElse(false);}
}
