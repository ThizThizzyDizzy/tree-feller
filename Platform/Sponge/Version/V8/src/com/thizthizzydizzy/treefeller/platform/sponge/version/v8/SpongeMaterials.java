package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.item.ItemType;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.registry.RegistryTypes;
import org.spongepowered.api.item.inventory.ItemStack;
final class SpongeMaterials{
    static final Map<String,BlockState> blocks=new LinkedHashMap<>();
    static final Map<String,ItemStack> items=new LinkedHashMap<>();
    static void initialize(){
        RegistryTypes.BLOCK_TYPE.get().streamEntries().forEach(e -> blocks.put(e.key().formatted(),e.value().defaultState()));
        RegistryTypes.ITEM_TYPE.get().streamEntries().forEach(e -> items.put(e.key().formatted(),ItemStack.of(e.value())));
    }
    static String name(String name){String id=name.toLowerCase(Locale.ROOT);return id.contains(":")?id:"minecraft:"+id;}
    static BlockState block(String name){if(name.contains("["))return BlockState.fromString(name(name));BlockState state=blocks.get(name(name));if(state==null)throw new IllegalArgumentException("Unknown block: "+name);return state;}
    static ItemStack item(String name){ItemStack item=items.get(name(name));if(item==null)throw new IllegalArgumentException("Unknown item: "+name);return item.copy();}
    static String name(BlockState state){return RegistryTypes.BLOCK_TYPE.get().valueKey(state.type()).formatted();}
    static String name(ItemType type){return RegistryTypes.ITEM_TYPE.get().valueKey(type).formatted();}
    private SpongeMaterials(){}
}
