package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.server.MinecraftServer;
public class FabricItemDefinitionV1_14 extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public FabricItemDefinitionV1_14(){}
    public FabricItemDefinitionV1_14(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        FabricMaterialsV1_14.itemType(material);
    }
    public class_1792 type(){return material==null ? null : FabricMaterialsV1_14.itemType(material);}
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        FabricItemDefinitionV1_14 copy = new FabricItemDefinitionV1_14();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){type();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(class_1799 stack){
        if(stack==null || stack.method_7960())return false;
        MinecraftServer server = FabricBackendV1_14.instance.server;
        FabricItemConnectorV1_14 item = new FabricItemConnectorV1_14(stack);
        if(material!=null && !type().equals(stack.method_7909()))return false;
        if(durability!=null && !durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null && !custom_name.applySingle(IntermediaryVersions.nbt.customName(server, stack)))return false;
        if(lore!=null){
            List<String> lines = IntermediaryVersions.nbt.lore(server, stack);
            if(!lore.applyMulti(lines::contains))return false;
        }
        if(attributes!=null && !attributes.applyMulti(flag -> {
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 1);
                case "HIDE_ATTRIBUTES":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 2);
                case "HIDE_UNBREAKABLE":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 4);
                case "HIDE_DESTROYS":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 8);
                case "HIDE_PLACED_ON":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 16);
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 32);
                case "HIDE_DYE":return IntermediaryVersions.nbt.hiddenFlag(server, stack, 64);
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null && !enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return (custom_model_data==null || matchesCustomModelData(IntermediaryVersions.nbt.customModelData(server, stack)))
                && (nbt==null || matchesItemNbt(IntermediaryVersions.nbt, IntermediaryVersions.nbt.writeItem(server, stack), IntermediaryVersions.nbt.itemDataKey()));
    }
}
