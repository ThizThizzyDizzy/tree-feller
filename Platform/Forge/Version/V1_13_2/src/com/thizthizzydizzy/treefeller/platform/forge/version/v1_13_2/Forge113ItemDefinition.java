package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public class Forge113ItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public Forge113ItemDefinition(){}
    public Forge113ItemDefinition(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        Forge113Materials.itemType(material);
    }
    public Item type(){return material==null ? null : Forge113Materials.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        Forge113ItemDefinition copy = new Forge113ItemDefinition();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){type();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(ItemStack stack){
        if(stack==null||stack.func_190926_b())return false;
        MinecraftServer server = Forge113Backend.instance.server;
        Forge113ItemConnector item = new Forge113ItemConnector(stack);
        if(material!=null&&!type().equals(stack.func_77973_b()))return false;
        if(durability!=null&&!durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null&&!custom_name.applySingle(Forge113Nbt.INSTANCE.customName(server, stack)))return false;
        if(lore!=null){
            List<String> actual = Forge113Nbt.INSTANCE.lore(server, stack);
            if(!lore.applyMulti(actual::contains))return false;
        }
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 1);
                case "HIDE_ATTRIBUTES":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 2);
                case "HIDE_UNBREAKABLE":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 4);
                case "HIDE_DESTROYS":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 8);
                case "HIDE_PLACED_ON":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 32);
                case "HIDE_DYE":return Forge113Nbt.INSTANCE.hiddenFlag(server, stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(Forge113Nbt.INSTANCE.customModelData(server, stack)))
                && (nbt==null || matchesItemNbt(Forge113Nbt.INSTANCE, Forge113Nbt.INSTANCE.writeItem(server, stack), Forge113Nbt.INSTANCE.itemDataKey()));
    }
}
