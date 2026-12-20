package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public final class SrgFlattenedMaterials{
    static final Map<String, BlockState> blocks = new LinkedHashMap<>();
    static final Map<String, Item> items = new LinkedHashMap<>();
    static void initialize(){
        blocks.clear();
        items.clear();
        Map<String, Block> rawBlocks = new LinkedHashMap<>();
        SrgFlattenedVersions.registries.collectBlocks(rawBlocks);
        rawBlocks.forEach((id, block) -> blocks.put(id, block.func_176223_P()));
        SrgFlattenedVersions.registries.collectItems(items);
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
                state = SrgFlattenedVersions.world.applyStateProperties(state, props);
            }
            return state;
        }
        BlockState state = blocks.get(name(name));
        if(state==null)throw new IllegalArgumentException("Unknown block: "+name);
        return state;
    }
    public static Item itemType(String name){
        Item item = items.get(name(name));
        if(item==null)throw new IllegalArgumentException("Unknown item: "+name);
        return item;
    }
    public static ItemStack item(String name){return new ItemStack(itemType(name));}
    public static String name(BlockState state){return SrgFlattenedVersions.registries.blockId(state.func_177230_c());}
    public static String name(Item item){return SrgFlattenedVersions.registries.itemId(item);}
    public static String resolveBlock(BlockState state){return Identifiers.resolve(IdentifierType.BLOCK, name(state));}
    private SrgFlattenedMaterials(){}
}
