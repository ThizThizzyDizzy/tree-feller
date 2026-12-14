package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
public class FabricItemDefinitionV26 extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public FabricItemDefinitionV26(){}
    public FabricItemDefinitionV26(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        FabricMaterialsV26.itemType(material);
    }
    public Item type(){return material==null ? null : FabricMaterialsV26.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        FabricItemDefinitionV26 copy = new FabricItemDefinitionV26();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){type();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(ItemStack stack){
        if(stack==null||stack.isEmpty())return false;
        FabricItemConnectorV26 item = new FabricItemConnectorV26(stack);
        if(material!=null&&!type().equals(stack.getItem()))return false;
        if(durability!=null&&!durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null){
            Component custom = stack.get(DataComponents.CUSTOM_NAME);
            if(!custom_name.applySingle(custom==null ? null : custom.getString()))return false;
        }
        if(lore!=null){
            ItemLore itemLore = stack.get(DataComponents.LORE);
            if(!lore.applyMulti(line -> itemLore!=null && itemLore.lines().stream().anyMatch(c -> c.getString().equals(line))))return false;
        }
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return FabricNbtV26.hiddenFlag(stack, 1);
                case "HIDE_ATTRIBUTES":return FabricNbtV26.hiddenFlag(stack, 2);
                case "HIDE_UNBREAKABLE":return FabricNbtV26.hiddenFlag(stack, 4);
                case "HIDE_DESTROYS":return FabricNbtV26.hiddenFlag(stack, 8);
                case "HIDE_PLACED_ON":return FabricNbtV26.hiddenFlag(stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return FabricNbtV26.hiddenFlag(stack, 32);
                case "HIDE_DYE":return FabricNbtV26.hiddenFlag(stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(FabricNbtV26.customModelData(stack)))
                && (nbt==null || matchesItemNbt(FabricNbtV26.INSTANCE, FabricNbtV26.item(stack), "components"));
    }
}
