package com.thizthizzydizzy.treefeller.platform.bukkit.core.definition;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.VariableIntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.EnchantmentRange;
import com.thizthizzydizzy.treefeller.core.config.structure.special.ItemDefinition;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitEnchantments;
import org.bukkit.Material;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers.WoodVariant;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class BukkitItemDefinition extends ItemDefinition{
    public VariableIntegerRange durability;

    public DualList<String> custom_name;

    public DualList<String> lore;

    public DualList<ItemFlag> attributes;

    public DualList<EnchantmentRange> enchantments;

    public BukkitItemDefinition(){
    }
    public BukkitItemDefinition(String str){
        material=Identifiers.resolve(IdentifierType.ITEM,readMaterial(str));
        type();
    }
    public Material type(){
        if(material==null)return null;
        Material type=(Material)Identifiers.nativeValue(IdentifierType.ITEM,material);
        if(type==null)throw new IllegalArgumentException("Unknown item material: "+material);
        return type;
    }
    @Override public void validate(){type();}
    @Override
    public Object asSimplified(){
        if(nbt==null&&durability==null&&custom_name==null&&lore==null&&custom_model_data==null&&attributes==null&&enchantments==null)
            return material==null?null:Identifiers.resolve(IdentifierType.ITEM,material);
        return this;
    }
    @Override
    protected String identityField(){return "material";}
    @Override
    protected ItemDefinition copyIdentity(){BukkitItemDefinition copy=new BukkitItemDefinition();copy.material=material;return copy;}
    public boolean matches(ItemStack stack){
        if(stack==null||stack.getType()==Material.AIR)
            return (material==null||type()==Material.AIR)&&durability==null&&custom_name==null
                    &&lore==null&&custom_model_data==null&&attributes==null&&enchantments==null&&nbt==null;
        if(material!=null){
            if(type()!=stack.getType())return false;
            WoodVariant variant=BukkitConnector.identifiers.woodVariant(material);
            if(variant!=null&&!variant.matches(stack.getDurability()))return false;
        }
        if(durability!=null&&!durability.matches(0, stack.getType().getMaxDurability(), stack.getType().getMaxDurability()-stack.getDurability()))
            return false;

        ItemMeta meta = stack.getItemMeta();
        if(custom_name!=null&&!custom_name.applySingle(meta==null?null:meta.getDisplayName()))
            return false;
        if(lore!=null&&!lore.applyMulti(line -> meta!=null&&meta.hasLore()&&meta.getLore().contains(line)))
            return false;
        if(attributes!=null&&!attributes.applyMulti(flag -> meta!=null&&meta.hasItemFlag(flag)))
            return false;
        if(enchantments!=null&&!enchantments.applyMulti(range -> range.matches(name -> enchantmentLevel(meta, name))))
            return false;
        if(custom_model_data!=null&&!matchesCustomModelData(customModelData(meta)))return false;
        return nbt==null||matchesItemNbt(BukkitConnector.nbt,
                BukkitConnector.nbt.item(stack),
                BukkitConnector.nbt.itemDataKey());
    }
    private static int enchantmentLevel(ItemMeta meta, String name){
        Enchantment enchantment = BukkitEnchantments.find(name);
        if(enchantment==null)throw new IllegalArgumentException("Unknown enchantment: "+name);
        return meta==null?0:meta.getEnchantLevel(enchantment);
    }
    private static Integer customModelData(ItemMeta meta){
        if(meta==null)return null;
        // The shared module compiles against Bukkit 1.8, before this API existed.
        try{
            if(!(Boolean)ItemMeta.class.getMethod("hasCustomModelData").invoke(meta))return null;
            return (Integer)ItemMeta.class.getMethod("getCustomModelData").invoke(meta);
        }catch(NoSuchMethodException ex){
            return null;
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Could not read custom model data", ex);
        }
    }
}
