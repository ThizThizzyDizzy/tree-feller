package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
public class Forge17ItemConnector implements IItemConnector{
    final ItemStack stack;
    public Forge17ItemConnector(ItemStack stack){this.stack = stack;}
    public int enchantment(String name){
        if(stack==null || stack.field_77990_d==null)return 0;
        String target = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(target.equals("durability"))target = "unbreaking";
        if(target.equals("loot_bonus_blocks"))target = "fortune";
        NBTTagList list = stack.field_77990_d.func_150295_c("ench", 10);
        for(int i = 0; i<list.func_74745_c(); i++){
            NBTTagCompound entry = list.func_150305_b(i);
            String resolved = LegacyIdentifiers.enchantment(entry.func_74765_d("id"));
            if(resolved!=null && resolved.replace("minecraft:", "").equals(target)){
                return entry.func_74765_d("lvl");
            }
        }
        return 0;
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        if(stack==null)return new Forge17ItemConnector(null);
        ItemStack copy = stack.func_77946_l();
        if(copy.field_77990_d!=null && copy.field_77990_d.func_150297_b("ench", 9)){
            NBTTagList list = copy.field_77990_d.func_150295_c("ench", 10);
            NBTTagList filtered = new NBTTagList();
            for(int i = 0; i<list.func_74745_c(); i++){
                NBTTagCompound entry = list.func_150305_b(i);
                int id = entry.func_74765_d("id");
                if((!fortune && id==35) || (!silkTouch && id==33))continue;
                filtered.func_74742_a(entry.func_74737_b());
            }
            copy.field_77990_d.func_74782_a("ench", filtered);
        }
        return new Forge17ItemConnector(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        Forge17ItemDefinition target = (Forge17ItemDefinition)definition;
        ItemStack converted;
        if(target.material==null){
            converted = stack==null ? null : stack.func_77946_l();
        }else{
            converted = Forge17Materials.item(target.material);
            if(stack!=null){
                converted.field_77994_a = stack.field_77994_a;
                if(stack.field_77990_d!=null)converted.field_77990_d = (NBTTagCompound)stack.field_77990_d.func_74737_b();
            }
        }
        if(converted!=null && target.appliesNbt(Forge17Nbt.INSTANCE)){
            byte[] merged = target.mergeItemNbt(Forge17Nbt.INSTANCE, Forge17Nbt.item(converted), "tag");
            converted = Forge17Nbt.item(merged);
        }
        return new Forge17ItemConnector(converted);
    }
    @Override public void setCount(int count){if(stack!=null)stack.field_77994_a = count;}
    @Override public void setDamage(int damage){if(stack!=null)stack.func_77964_b(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? (stack==null || stack.field_77994_a<=0) : ((Forge17ItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return Forge17Materials.name(stack);}
    @Override public int getMaxDurability(){return stack==null ? 0 : stack.func_77958_k();}
    @Override public int getCurrentDurability(){
        if(stack==null)return 0;
        int max = stack.func_77958_k();
        return max<=0 ? 0 : Math.max(0, max - stack.func_77952_i());
    }
    @Override public int getCount(){return stack==null ? 0 : stack.field_77994_a;}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){
        return stack!=null && stack.field_77990_d!=null && stack.field_77990_d.func_74767_n("Unbreakable");
    }
}
