package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
final class FabricMaterialsV26{
    static final Map<String, BlockState> blocks = new LinkedHashMap<>();
    static final Map<String, Item> items = new LinkedHashMap<>();
    static void initialize(){
        blocks.clear();
        items.clear();
        for(Block block : BuiltInRegistries.BLOCK){
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if(id!=null)blocks.put(id.toString(), block.defaultBlockState());
        }
        for(Item item : BuiltInRegistries.ITEM){
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if(id!=null)items.put(id.toString(), item);
        }
    }
    static String name(String name){
        String id = name.toLowerCase(Locale.ROOT);
        return id.contains(":") ? id : "minecraft:"+id;
    }
    static BlockState block(String name){
        if(name.contains("[")){
            int idx = name.indexOf('[');
            BlockState state = block(name.substring(0, idx));
            String props = name.substring(idx+1, name.endsWith("]") ? name.length()-1 : name.length());
            if(!props.isEmpty()){
                for(String entry : props.split(",")){
                    String[] pair = entry.split("=", 2);
                    if(pair.length!=2)throw new IllegalArgumentException("Invalid block state property: "+entry);
                    Property<?> property = state.getBlock().getStateDefinition().getProperty(pair[0].trim());
                    if(property==null)throw new IllegalArgumentException("Unknown block property "+pair[0]+" on "+name);
                    state = applyProperty(state, property, pair[1].trim());
                }
            }
            return state;
        }
        BlockState state = blocks.get(name(name));
        if(state==null)throw new IllegalArgumentException("Unknown block: "+name);
        return state;
    }
    private static <T extends Comparable<T>> BlockState applyProperty(BlockState state, Property<T> property, String value){
        return property.getValue(value)
                .map(v -> state.setValue(property, v))
                .orElseThrow(() -> new IllegalArgumentException("Invalid value "+value+" for property "+property.getName()));
    }
    static Item itemType(String name){
        Item item = items.get(name(name));
        if(item==null)throw new IllegalArgumentException("Unknown item: "+name);
        return item;
    }
    static ItemStack item(String name){
        return new ItemStack(itemType(name));
    }
    static String name(BlockState state){
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }
    static String name(Item item){
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
    static String resolveBlock(BlockState state){
        return Identifiers.resolve(IdentifierType.BLOCK, name(state));
    }
    private FabricMaterialsV26(){}
}
