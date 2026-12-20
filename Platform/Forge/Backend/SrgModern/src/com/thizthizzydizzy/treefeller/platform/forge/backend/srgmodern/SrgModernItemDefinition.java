package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public class SrgModernItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public SrgModernItemDefinition(){}
    public SrgModernItemDefinition(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        SrgModernMaterials.itemType(material);
    }
    public Item type(){return material==null ? null : SrgModernMaterials.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        SrgModernItemDefinition copy = new SrgModernItemDefinition();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){type();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(ItemStack stack){
        if(stack==null||stack.m_41619_())return false;
        MinecraftServer server = SrgModernBackend.instance.server;
        SrgModernItemConnector item = new SrgModernItemConnector(stack);
        if(material!=null&&!type().equals(stack.m_41720_()))return false;
        if(durability!=null&&!durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null&&!custom_name.applySingle(SrgModernVersions.nbt.customName(server, stack)))return false;
        if(lore!=null){
            List<String> actual = SrgModernVersions.nbt.lore(server, stack);
            if(!lore.applyMulti(actual::contains))return false;
        }
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return SrgModernVersions.nbt.hiddenFlag(server, stack, 1);
                case "HIDE_ATTRIBUTES":return SrgModernVersions.nbt.hiddenFlag(server, stack, 2);
                case "HIDE_UNBREAKABLE":return SrgModernVersions.nbt.hiddenFlag(server, stack, 4);
                case "HIDE_DESTROYS":return SrgModernVersions.nbt.hiddenFlag(server, stack, 8);
                case "HIDE_PLACED_ON":return SrgModernVersions.nbt.hiddenFlag(server, stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return SrgModernVersions.nbt.hiddenFlag(server, stack, 32);
                case "HIDE_DYE":return SrgModernVersions.nbt.hiddenFlag(server, stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(SrgModernVersions.nbt.customModelData(server, stack)))
                && (nbt==null || matchesItemNbt(SrgModernVersions.nbt, SrgModernVersions.nbt.writeItem(server, stack), SrgModernVersions.nbt.itemDataKey()));
    }
}
