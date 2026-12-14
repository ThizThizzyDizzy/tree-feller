package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import java.util.Locale;
import net.minecraft.class_1071;
import net.minecraft.class_322;
import net.minecraft.class_474;
public class FabricItemConnectorV1_7_10 implements IItemConnector{
    final class_1071 stack;
    public FabricItemConnectorV1_7_10(class_1071 stack){this.stack = stack;}
    public int enchantment(String name){
        if(stack==null || stack.field_4379==null)return 0;
        String target = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(target.equals("durability"))target = "unbreaking";
        if(target.equals("loot_bonus_blocks"))target = "fortune";
        class_474 list = stack.field_4379.method_7348("ench", 10);
        for(int i = 0; i<list.method_1219(); i++){
            class_322 entry = list.method_7352(i);
            String resolved = LegacyIdentifiers.enchantment(entry.method_823("id"));
            if(resolved!=null && resolved.replace("minecraft:", "").equals(target)){
                return entry.method_823("lvl");
            }
        }
        return 0;
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        if(stack==null)return new FabricItemConnectorV1_7_10(null);
        class_1071 copy = stack.method_3442();
        if(copy.field_4379!=null && copy.field_4379.method_7346("ench", 9)){
            class_474 list = copy.field_4379.method_7348("ench", 10);
            class_474 filtered = new class_474();
            for(int i = 0; i<list.method_1219(); i++){
                class_322 entry = list.method_7352(i);
                int id = entry.method_823("id");
                if((!fortune && id==35) || (!silkTouch && id==33))continue;
                filtered.method_7351(entry.method_1651());
            }
            copy.field_4379.method_814("ench", filtered);
        }
        return new FabricItemConnectorV1_7_10(copy);
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        FabricItemDefinitionV1_7_10 target = (FabricItemDefinitionV1_7_10)definition;
        class_1071 converted;
        if(target.material==null){
            converted = stack==null ? null : stack.method_3442();
        }else{
            converted = FabricMaterialsV1_7_10.item(target.material);
            if(stack!=null){
                converted.field_4376 = stack.field_4376;
                if(stack.field_4379!=null)converted.field_4379 = (class_322)stack.field_4379.method_1651();
            }
        }
        if(converted!=null && target.appliesNbt(FabricNbtV1_7_10.INSTANCE)){
            byte[] merged = target.mergeItemNbt(FabricNbtV1_7_10.INSTANCE, FabricNbtV1_7_10.item(converted), "tag");
            converted = FabricNbtV1_7_10.item(merged);
        }
        return new FabricItemConnectorV1_7_10(converted);
    }
    @Override public void setCount(int count){if(stack!=null)stack.field_4376 = count;}
    @Override public void setDamage(int damage){if(stack!=null)stack.method_3422(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? (stack==null || stack.field_4376<=0) : ((FabricItemDefinitionV1_7_10)definition).matches(stack);
    }
    @Override public Object getItemId(){return FabricMaterialsV1_7_10.name(stack);}
    @Override public int getMaxDurability(){return stack==null ? 0 : stack.method_3441();}
    @Override public int getCurrentDurability(){
        if(stack==null)return 0;
        int max = stack.method_3441();
        return max<=0 ? 0 : Math.max(0, max - stack.method_3439());
    }
    @Override public int getCount(){return stack==null ? 0 : stack.field_4376;}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){
        return stack!=null && stack.field_4379!=null && stack.field_4379.method_833("Unbreakable");
    }
}
