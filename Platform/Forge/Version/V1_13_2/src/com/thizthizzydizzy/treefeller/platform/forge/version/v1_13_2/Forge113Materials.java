package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
public final class Forge113Materials{
    static final Map<String, IBlockState> blocks = new LinkedHashMap<>();
    static final Map<String, Item> items = new LinkedHashMap<>();
    static void initialize(){
        blocks.clear();
        items.clear();
        Map<String, Block> rawBlocks = new LinkedHashMap<>();
        Forge113Ops.collectBlocks(rawBlocks);
        rawBlocks.forEach((id, block) -> blocks.put(id, block.func_176223_P()));
        Forge113Ops.collectItems(items);
    }
    public static String name(String name){
        String id = name.toLowerCase(Locale.ROOT);
        return id.contains(":") ? id : "minecraft:"+id;
    }
    public static IBlockState block(String name){
        if(name.contains("[")){
            int idx = name.indexOf('[');
            IBlockState state = block(name.substring(0, idx));
            String props = name.substring(idx+1, name.endsWith("]") ? name.length()-1 : name.length());
            if(!props.isEmpty()){
                state = Forge113Ops.applyStateProperties(state, props);
            }
            return state;
        }
        IBlockState state = blocks.get(name(name));
        if(state==null)throw new IllegalArgumentException("Unknown block: "+name);
        return state;
    }
    public static Item itemType(String name){
        Item item = items.get(name(name));
        if(item==null)throw new IllegalArgumentException("Unknown item: "+name);
        return item;
    }
    public static ItemStack item(String name){return new ItemStack(itemType(name));}
    public static String name(IBlockState state){return Forge113Ops.blockId(state.func_177230_c());}
    public static String name(Item item){return Forge113Ops.itemId(item);}
    public static String resolveBlock(IBlockState state){return Identifiers.resolve(IdentifierType.BLOCK, name(state));}
    private Forge113Materials(){}
}
