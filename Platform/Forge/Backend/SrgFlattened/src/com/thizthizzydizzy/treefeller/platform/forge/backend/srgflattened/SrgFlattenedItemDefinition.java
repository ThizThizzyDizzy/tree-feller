package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
public class SrgFlattenedItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public SrgFlattenedItemDefinition(){}
    public SrgFlattenedItemDefinition(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        SrgFlattenedMaterials.itemType(material);
    }
    public Item type(){return material==null ? null : SrgFlattenedMaterials.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        SrgFlattenedItemDefinition copy = new SrgFlattenedItemDefinition();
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
        MinecraftServer server = SrgFlattenedBackend.instance.server;
        SrgFlattenedItemConnector item = new SrgFlattenedItemConnector(stack);
        if(material!=null&&!type().equals(stack.func_77973_b()))return false;
        if(durability!=null&&!durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null&&!custom_name.applySingle(SrgFlattenedVersions.nbt.customName(server, stack)))return false;
        if(lore!=null){
            List<String> actual = SrgFlattenedVersions.nbt.lore(server, stack);
            if(!lore.applyMulti(actual::contains))return false;
        }
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 1);
                case "HIDE_ATTRIBUTES":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 2);
                case "HIDE_UNBREAKABLE":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 4);
                case "HIDE_DESTROYS":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 8);
                case "HIDE_PLACED_ON":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 32);
                case "HIDE_DYE":return SrgFlattenedVersions.nbt.hiddenFlag(server, stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(SrgFlattenedVersions.nbt.customModelData(server, stack)))
                && (nbt==null || matchesItemNbt(SrgFlattenedVersions.nbt, SrgFlattenedVersions.nbt.writeItem(server, stack), SrgFlattenedVersions.nbt.itemDataKey()));
    }
}
