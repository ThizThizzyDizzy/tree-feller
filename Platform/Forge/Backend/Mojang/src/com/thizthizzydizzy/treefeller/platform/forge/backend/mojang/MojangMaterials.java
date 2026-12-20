package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
public final class MojangMaterials{
    static final Map<String, BlockState> blocks = new LinkedHashMap<>();
    static final Map<String, Item> items = new LinkedHashMap<>();
    static void initialize(){
        blocks.clear();
        items.clear();
        Map<String, Block> rawBlocks = new LinkedHashMap<>();
        MojangVersions.registries.collectBlocks(rawBlocks);
        rawBlocks.forEach((id, block) -> blocks.put(id, block.defaultBlockState()));
        MojangVersions.registries.collectItems(items);
    }
    public static String name(String name){
        String id = name.toLowerCase(Locale.ROOT);
        return id.contains(":") ? id : "minecraft:"+id;
    }
    public static BlockState block(String name){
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
    public static Item itemType(String name){
        Item item = items.get(name(name));
        if(item==null)throw new IllegalArgumentException("Unknown item: "+name);
        return item;
    }
    public static ItemStack item(String name){return new ItemStack(itemType(name));}
    public static String name(BlockState state){return MojangVersions.registries.blockId(state.getBlock());}
    public static String name(Item item){return MojangVersions.registries.itemId(item);}
    public static String resolveBlock(BlockState state){return Identifiers.resolve(IdentifierType.BLOCK, name(state));}
    private MojangMaterials(){}
}
