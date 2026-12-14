package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
public final class FabricMaterialsV1_14{
    static final Map<String, class_2680> blocks = new LinkedHashMap<>();
    static final Map<String, class_1792> items = new LinkedHashMap<>();
    static void initialize(){
        blocks.clear();
        items.clear();
        Map<String, class_2248> rawBlocks = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectBlocks(rawBlocks);
        rawBlocks.forEach((id, block) -> blocks.put(id, block.method_9564()));
        IntermediaryVersions.registries.collectItems(items);
    }
    public static String name(String name){
        String id = name.toLowerCase(Locale.ROOT);
        return id.contains(":") ? id : "minecraft:"+id;
    }
    static class_2680 block(String name){
        if(name.contains("[")){
            int idx = name.indexOf('[');
            class_2680 state = block(name.substring(0, idx));
            String props = name.substring(idx+1, name.endsWith("]") ? name.length()-1 : name.length());
            if(!props.isEmpty()){
                for(String entry : props.split(",")){
                    String[] pair = entry.split("=", 2);
                    if(pair.length!=2)throw new IllegalArgumentException("Invalid block state property: "+entry);
                    class_2769<?> property = IntermediaryVersions.world.blockOf(state).method_9595().method_11663(pair[0].trim());
                    if(property==null)throw new IllegalArgumentException("Unknown block property "+pair[0]+" on "+name);
                    state = applyProperty(state, property, pair[1].trim());
                }
            }
            return state;
        }
        class_2680 state = blocks.get(name(name));
        if(state==null)throw new IllegalArgumentException("Unknown block: "+name);
        return state;
    }
    private static <T extends Comparable<T>> class_2680 applyProperty(class_2680 state, class_2769<T> property, String value){
        return IntermediaryVersions.world.setProperty(state, property, value, true);
    }
    static class_1792 itemType(String name){
        class_1792 item = items.get(name(name));
        if(item==null)throw new IllegalArgumentException("Unknown item: "+name);
        return item;
    }
    static class_1799 item(String name){
        return new class_1799(itemType(name));
    }
    public static String name(class_2680 state){
        return IntermediaryVersions.registries.blockId(IntermediaryVersions.world.blockOf(state));
    }
    static String name(class_1792 item){
        return IntermediaryVersions.registries.itemId(item);
    }
    static String resolveBlock(class_2680 state){
        return Identifiers.resolve(IdentifierType.BLOCK, name(state));
    }
    private FabricMaterialsV1_14(){}
}
