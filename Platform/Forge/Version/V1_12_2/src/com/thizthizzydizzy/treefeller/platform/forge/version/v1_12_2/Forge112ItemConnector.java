package com.thizthizzydizzy.treefeller.platform.forge.version.v1_12_2;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
public class Forge112ItemConnector implements IItemConnector{
    final ItemStack stack;
    public Forge112ItemConnector(ItemStack stack){this.stack = stack;}
    public int enchantment(String name){
        if(stack==null || stack.func_77978_p()==null)return 0;
        String target = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(target.equals("durability"))target = "unbreaking";
        if(target.equals("loot_bonus_blocks"))target = "fortune";
        NBTTagList list = stack.func_77978_p().func_150295_c("ench", 10);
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
        if(stack==null)return new Forge112ItemConnector(null);
        ItemStack copy = stack.func_77946_l();
        if(copy.func_77978_p()!=null && copy.func_77978_p().func_150297_b("ench", 9)){
            NBTTagList list = copy.func_77978_p().func_150295_c("ench", 10);
            NBTTagList filtered = new NBTTagList();
            for(int i = 0; i<list.func_74745_c(); i++){
                NBTTagCompound entry = list.func_150305_b(i);
                int id = entry.func_74765_d("id");
                if((!fortune && id==35) || (!silkTouch && id==33))continue;
                filtered.func_74742_a(entry.func_74737_b());
            }
            copy.func_77978_p().func_74782_a("ench", filtered);
        }
        return new Forge112ItemConnector(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        Forge112ItemDefinition target = (Forge112ItemDefinition)definition;
        ItemStack converted;
        if(target.material==null){
            converted = stack==null ? null : stack.func_77946_l();
        }else{
            converted = Forge112Materials.item(target.material);
            if(stack!=null){
                converted.func_190920_e(stack.func_190916_E());
                if(stack.func_77978_p()!=null)converted.func_77982_d((NBTTagCompound)stack.func_77978_p().func_74737_b());
            }
        }
        if(converted!=null && target.appliesNbt(Forge112Nbt.INSTANCE)){
            byte[] merged = target.mergeItemNbt(Forge112Nbt.INSTANCE, Forge112Nbt.item(converted), "tag");
            converted = Forge112Nbt.item(merged);
        }
        return new Forge112ItemConnector(converted);
    }
    @Override public void setCount(int count){if(stack!=null)stack.func_190920_e(count);}
    @Override public void setDamage(int damage){if(stack!=null)stack.func_77964_b(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? (stack==null || stack.func_190916_E()<=0) : ((Forge112ItemDefinition)definition).matches(stack);
    }
    @Override public Object getItemId(){return Forge112Materials.name(stack);}
    @Override public int getMaxDurability(){return stack==null ? 0 : stack.func_77958_k();}
    @Override public int getCurrentDurability(){
        if(stack==null)return 0;
        int max = stack.func_77958_k();
        return max<=0 ? 0 : Math.max(0, max - stack.func_77952_i());
    }
    @Override public int getCount(){return stack==null ? 0 : stack.func_190916_E();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){
        return stack!=null && stack.func_77978_p()!=null && stack.func_77978_p().func_74767_n("Unbreakable");
    }
}
