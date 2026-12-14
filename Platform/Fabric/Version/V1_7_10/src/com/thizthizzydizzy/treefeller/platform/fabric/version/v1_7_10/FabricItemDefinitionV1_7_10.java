package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1071;
import net.minecraft.class_322;
import net.minecraft.class_474;
public class FabricItemDefinitionV1_7_10 extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public FabricItemDefinitionV1_7_10(){}
    public FabricItemDefinitionV1_7_10(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        FabricMaterialsV1_7_10.itemEntry(material);
    }
    public FabricMaterialsV1_7_10.ItemEntry entry(){
        return material==null ? null : FabricMaterialsV1_7_10.itemEntry(material);
    }
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        FabricItemDefinitionV1_7_10 copy = new FabricItemDefinitionV1_7_10();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){entry();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(class_1071 stack){
        if(stack==null || stack.field_4376<=0)return false;
        FabricItemConnectorV1_7_10 item = new FabricItemConnectorV1_7_10(stack);
        if(material!=null){
            FabricMaterialsV1_7_10.ItemEntry expected = entry();
            if(expected.item!=stack.method_3421())return false;
            if(expected.matchMeta && stack.method_3439()!=expected.meta)return false;
        }
        if(durability!=null && !durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null){
            String name = null;
            if(stack.field_4379!=null && stack.field_4379.method_820("display")){
                class_322 display = stack.field_4379.method_831("display");
                if(display.method_820("Name"))name = display.method_828("Name");
            }
            if(!custom_name.applySingle(name))return false;
        }
        if(lore!=null){
            List<String> lines = new ArrayList<>();
            if(stack.field_4379!=null && stack.field_4379.method_820("display")){
                class_474 list = stack.field_4379.method_831("display").method_7348("Lore", 8);
                for(int i = 0; i<list.method_1219(); i++)lines.add(list.method_7357(i));
            }
            if(!lore.applyMulti(lines::contains))return false;
        }
        if(attributes!=null && !attributes.applyMulti(flag -> {
            int flags = stack.field_4379==null ? 0 : stack.field_4379.method_824("HideFlags");
            switch(flag.toUpperCase(Locale.ROOT)){
                case "HIDE_ENCHANTS":return (flags & 1)!=0;
                case "HIDE_ATTRIBUTES":return (flags & 2)!=0;
                case "HIDE_UNBREAKABLE":return (flags & 4)!=0;
                case "HIDE_DESTROYS":return (flags & 8)!=0;
                case "HIDE_PLACED_ON":return (flags & 16)!=0;
                case "HIDE_POTION_EFFECTS":
                case "HIDE_ADDITIONAL_TOOLTIP":return (flags & 32)!=0;
                case "HIDE_DYE":return (flags & 64)!=0;
                default:throw new IllegalArgumentException("Unknown item attribute: "+flag);
            }
        }))return false;
        if(enchantments!=null && !enchantments.applyMulti(range -> range.matches(item::enchantment)))return false;
        return nbt==null || matchesItemNbt(FabricNbtV1_7_10.INSTANCE, FabricNbtV1_7_10.item(stack), "tag");
    }
}
