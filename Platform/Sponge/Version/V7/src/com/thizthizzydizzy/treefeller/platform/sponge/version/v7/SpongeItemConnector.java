package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import org.spongepowered.common.item.inventory.util.ItemStackUtil;
import java.util.Locale;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.inventory.ItemStack;
public class SpongeItemConnector implements IItemConnector{
    final ItemStack stack;
    public SpongeItemConnector(ItemStack stack){this.stack=stack;}
    public int enchantment(String name){
        String id=name.toLowerCase(Locale.ROOT).replace("minecraft:","");
        if(id.equals("durability"))id="unbreaking";
        if(id.equals("loot_bonus_blocks"))id="fortune";
        for(Enchantment e:stack.get(Keys.ITEM_ENCHANTMENTS).orElse(Collections.emptyList()))if(e.getType().getId().replace("minecraft:","").equals(id))return e.getLevel();
        return 0;
    }
    @Override public IItemConnector copyForDrops(boolean fortune,boolean silkTouch){
        ItemStack copy=stack.copy();List<Enchantment> enchantments=new ArrayList<>(copy.get(Keys.ITEM_ENCHANTMENTS).orElse(Collections.emptyList()));
        enchantments.removeIf(e -> (!fortune&&e.getType().getId().equals("minecraft:fortune"))||(!silkTouch&&e.getType().getId().equals("minecraft:silk_touch")));
        copy.offer(Keys.ITEM_ENCHANTMENTS,enchantments);return new SpongeItemConnector(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        SpongeItemDefinition target=(SpongeItemDefinition)definition;
        ItemStack converted=target.material==null?stack.copy():SpongeNbt.withMaterial(stack,SpongeMaterials.item(target.material));
        converted.setQuantity(stack.getQuantity());
        if(target.appliesNbt(SpongeNbt.INSTANCE))converted=SpongeNbt.item(target.mergeItemNbt(SpongeNbt.INSTANCE,SpongeNbt.item(converted),"tag"));
        return new SpongeItemConnector(converted);
    }
    @Override public void setCount(int count){stack.setQuantity(count);}
    @Override public void setDamage(int damage){stack.offer(Keys.ITEM_DURABILITY,Math.max(0,getMaxDurability()-damage));}
    @Override public boolean matches(IItemDefinition definition){return definition==null?stack.isEmpty():((SpongeItemDefinition)definition).matches(stack);}
    @Override public Object getItemId(){return SpongeMaterials.identifier(stack);}
    @Override public int getMaxDurability(){return ItemStackUtil.toNative(stack).func_77958_k();}
    @Override public int getCurrentDurability(){return stack.get(Keys.ITEM_DURABILITY).orElse(0);}
    @Override public int getCount(){return stack.getQuantity();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){return stack.get(Keys.UNBREAKABLE).orElse(false);}
}
