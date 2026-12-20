package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
public class MojangItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public MojangItemDefinition(){}
    public MojangItemDefinition(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        MojangMaterials.itemType(material);
    }
    public Item type(){return material==null ? null : MojangMaterials.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        MojangItemDefinition copy = new MojangItemDefinition();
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
        MinecraftServer server = MojangBackend.instance.server;
        MojangItemConnector item = new MojangItemConnector(stack);
        if(material!=null&&!type().equals(stack.getItem()))return false;
        if(durability!=null&&!durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null&&!custom_name.applySingle(MojangVersions.nbt.customName(server, stack)))return false;
        if(lore!=null){
            List<String> actual = MojangVersions.nbt.lore(server, stack);
            if(!lore.applyMulti(actual::contains))return false;
        }
        if(attributes!=null&&!attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return MojangVersions.nbt.hiddenFlag(server, stack, 1);
                case "HIDE_ATTRIBUTES":return MojangVersions.nbt.hiddenFlag(server, stack, 2);
                case "HIDE_UNBREAKABLE":return MojangVersions.nbt.hiddenFlag(server, stack, 4);
                case "HIDE_DESTROYS":return MojangVersions.nbt.hiddenFlag(server, stack, 8);
                case "HIDE_PLACED_ON":return MojangVersions.nbt.hiddenFlag(server, stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return MojangVersions.nbt.hiddenFlag(server, stack, 32);
                case "HIDE_DYE":return MojangVersions.nbt.hiddenFlag(server, stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(MojangVersions.nbt.customModelData(server, stack)))
                && (nbt==null || matchesItemNbt(MojangVersions.nbt, MojangVersions.nbt.writeItem(server, stack), MojangVersions.nbt.itemDataKey()));
    }
}
