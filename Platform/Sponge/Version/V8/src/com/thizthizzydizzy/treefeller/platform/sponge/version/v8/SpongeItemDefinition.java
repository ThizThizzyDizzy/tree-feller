package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import java.util.Locale;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.item.ItemType;
import org.spongepowered.api.item.inventory.ItemStack;
public class SpongeItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public SpongeItemDefinition(){}
    public SpongeItemDefinition(String value){material=Identifiers.resolve(IdentifierType.ITEM,readMaterial(value));SpongeMaterials.item(material);}
    public ItemType type(){return material==null?null:SpongeMaterials.item(material).type();}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){SpongeItemDefinition copy=new SpongeItemDefinition();copy.material=material;return copy;}
    @Override public void validate(){type();}
    @Override public Object asSimplified(){return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null?Identifiers.resolve(IdentifierType.ITEM,material):this;}
    public boolean matches(ItemStack stack){
        SpongeItemConnector item=new SpongeItemConnector(stack);
        if(material!=null&&!type().equals(stack.type()))return false;
        if(durability!=null&&!durability.matches(0,item.getMaxDurability(),item.getCurrentDurability()))return false;
        if(custom_name!=null&&!custom_name.applySingle(stack.get(Keys.CUSTOM_NAME).map(t -> PlainTextComponentSerializer.plainText().serialize(t)).orElse(null)))return false;
        if(lore!=null&&!lore.applyMulti(line -> stack.get(Keys.LORE).map(lines -> lines.stream().anyMatch(t -> PlainTextComponentSerializer.plainText().serialize(t).equals(line))).orElse(false)))return false;
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return SpongeNbt.hiddenFlag(stack,1);
                case "HIDE_ATTRIBUTES":return SpongeNbt.hiddenFlag(stack,2);
                case "HIDE_UNBREAKABLE":return SpongeNbt.hiddenFlag(stack,4);
                case "HIDE_DESTROYS":return SpongeNbt.hiddenFlag(stack,8);
                case "HIDE_PLACED_ON":return SpongeNbt.hiddenFlag(stack,16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return SpongeNbt.hiddenFlag(stack,32);
                case "HIDE_DYE":return SpongeNbt.hiddenFlag(stack,64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null||matchesCustomModelData(SpongeNbt.customModelData(stack)))&&(nbt==null||matchesItemNbt(SpongeNbt.INSTANCE,SpongeNbt.item(stack),SpongeNbt.itemDataKey()));
    }
}
