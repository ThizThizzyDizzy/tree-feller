package com.thizthizzydizzy.treefeller.platform.forge.version.v1_10_2;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
public class Forge110ItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;
    public DualList<String> custom_name;
    public DualList<String> lore;
    public DualList<String> attributes;
    public DualList<EnchantmentRange> enchantments;
    public Forge110ItemDefinition(){}
    public Forge110ItemDefinition(String value){
        material = Identifiers.resolve(IdentifierType.ITEM, readMaterial(value));
        Forge110Materials.itemEntry(material);
    }
    public Forge110Materials.ItemEntry entry(){
        return material==null ? null : Forge110Materials.itemEntry(material);
    }
    @Override protected String identityField(){return "material";}
    @Override protected ItemDefinition copyIdentity(){
        Forge110ItemDefinition copy = new Forge110ItemDefinition();
        copy.material = material;
        return copy;
    }
    @Override public void validate(){entry();}
    @Override public Object asSimplified(){
        return durability==null&&custom_name==null&&lore==null&&attributes==null&&enchantments==null&&custom_model_data==null&&nbt==null
                ? Identifiers.resolve(IdentifierType.ITEM, material) : this;
    }
    public boolean matches(ItemStack stack){
        if(stack==null || stack.field_77994_a<=0)return false;
        Forge110ItemConnector item = new Forge110ItemConnector(stack);
        if(material!=null){
            Forge110Materials.ItemEntry expected = entry();
            if(expected.item!=stack.func_77973_b())return false;
            if(expected.matchMeta && stack.func_77952_i()!=expected.meta)return false;
        }
        if(durability!=null && !durability.matches(0, item.getMaxDurability(), item.getCurrentDurability()))return false;
        if(custom_name!=null){
            String name = null;
            if(stack.func_77978_p()!=null && stack.func_77978_p().func_74764_b("display")){
                NBTTagCompound display = stack.func_77978_p().func_74775_l("display");
                if(display.func_74764_b("Name"))name = display.func_74779_i("Name");
            }
            if(!custom_name.applySingle(name))return false;
        }
        if(lore!=null){
            List<String> lines = new ArrayList<>();
            if(stack.func_77978_p()!=null && stack.func_77978_p().func_74764_b("display")){
                NBTTagList list = stack.func_77978_p().func_74775_l("display").func_150295_c("Lore", 8);
                for(int i = 0; i<list.func_74745_c(); i++)lines.add(list.func_150307_f(i));
            }
            if(!lore.applyMulti(lines::contains))return false;
        }
        if(attributes!=null && !attributes.applyMulti(flag -> {
            int flags = stack.func_77978_p()==null ? 0 : stack.func_77978_p().func_74762_e("HideFlags");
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
        return nbt==null || matchesItemNbt(Forge110Nbt.INSTANCE, Forge110Nbt.item(stack), "tag");
    }
}
