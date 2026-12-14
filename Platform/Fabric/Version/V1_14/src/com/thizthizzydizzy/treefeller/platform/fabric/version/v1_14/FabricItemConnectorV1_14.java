package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
public class FabricItemConnectorV1_14 implements IItemConnector{
    final class_1799 stack;
    public FabricItemConnectorV1_14(class_1799 stack){
        this.stack = stack==null ? class_1799.field_8037 : stack;
    }
    public int enchantment(String name){
        return IntermediaryVersions.nbt.enchantmentLevel(FabricBackendV1_14.instance.server, stack, name);
    }
    @Override public IItemConnector copyForDrops(boolean fortune, boolean silkTouch){
        return new FabricItemConnectorV1_14(IntermediaryVersions.nbt.copyForDrops(FabricBackendV1_14.instance.server, stack, fortune, silkTouch));
    }
    @Override public IItemConnector convert(IItemDefinition definition){
        FabricItemDefinitionV1_14 target = (FabricItemDefinitionV1_14)definition;
        class_1799 converted;
        if(target.material==null){
            converted = stack.method_7972();
        }else{
            class_2487 tag = IntermediaryVersions.nbt.fromBytes(IntermediaryVersions.nbt.writeItem(FabricBackendV1_14.instance.server, stack));
            tag.method_10582("id", FabricMaterialsV1_14.name(FabricMaterialsV1_14.itemType(target.material)));
            converted = IntermediaryVersions.nbt.readItem(FabricBackendV1_14.instance.server, IntermediaryNbtOpsV1_14.toBytes(tag));
        }
        converted.method_7939(stack.method_7947());
        if(target.appliesNbt(IntermediaryVersions.nbt)){
            byte[] merged = target.mergeItemNbt(IntermediaryVersions.nbt,
                    IntermediaryVersions.nbt.writeItem(FabricBackendV1_14.instance.server, converted),
                    IntermediaryVersions.nbt.itemDataKey());
            converted = IntermediaryVersions.nbt.readItem(FabricBackendV1_14.instance.server, merged);
        }
        return new FabricItemConnectorV1_14(converted);
    }
    @Override public void setCount(int count){stack.method_7939(count);}
    @Override public void setDamage(int damage){stack.method_7974(Math.max(0, damage));}
    @Override public boolean matches(IItemDefinition definition){
        return definition==null ? stack.method_7960() : ((FabricItemDefinitionV1_14)definition).matches(stack);
    }
    @Override public Object getItemId(){return FabricMaterialsV1_14.name(stack.method_7909());}
    @Override public int getMaxDurability(){return stack.method_7936();}
    @Override public int getCurrentDurability(){
        int max = stack.method_7936();
        return max<=0 ? 0 : Math.max(0, max - stack.method_7919());
    }
    @Override public int getCount(){return stack.method_7947();}
    @Override public int getUnbreakingLevel(){return enchantment("unbreaking");}
    @Override public boolean isUnbreakable(){
        return IntermediaryVersions.nbt.isUnbreakable(FabricBackendV1_14.instance.server, stack);
    }
}
