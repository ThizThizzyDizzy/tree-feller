package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.block.Block;
final class Forge18Materials{
    static final class BlockEntry{
        final Block block;
        final int meta;
        final boolean matchMeta;
        BlockEntry(Block block, int meta, boolean matchMeta){
            this.block = block;
            this.meta = meta;
            this.matchMeta = matchMeta;
        }
    }
    static final class ItemEntry{
        final Item item;
        final int meta;
        final boolean matchMeta;
        ItemEntry(Item item, int meta, boolean matchMeta){
            this.item = item;
            this.meta = meta;
            this.matchMeta = matchMeta;
        }
        ItemStack create(){return new ItemStack(item, 1, meta);}
    }
    static final Map<String, BlockEntry> blocks = new LinkedHashMap<>();
    static final Map<String, ItemEntry> items = new LinkedHashMap<>();
    static Block airBlock;
    private static final String[] COLORS = {
        "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };
    private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
    static void initialize(){
        blocks.clear();
        items.clear();
        for(Object obj : Block.field_149771_c){
            if(!(obj instanceof Block))continue;
            Block block = (Block)obj;
            Object key = (Block.field_149771_c.func_177774_c(block)==null ? null : Block.field_149771_c.func_177774_c(block).toString()); String id = key==null ? null : key.toString();
            if(id!=null)blocks.put(qualify(id), new BlockEntry(block, 0, false));
        }
        BlockEntry air = blocks.get("minecraft:air");
        airBlock = air!=null ? air.block : null;
        for(Object obj : Item.field_150901_e){
            if(!(obj instanceof Item))continue;
            Item item = (Item)obj;
            Object key = (Item.field_150901_e.func_177774_c(item)==null ? null : Item.field_150901_e.func_177774_c(item).toString()); String id = key==null ? null : key.toString();
            if(id!=null)items.put(qualify(id), new ItemEntry(item, 0, false));
        }
        alias("minecraft:grass_block", "minecraft:grass");
        alias("minecraft:snow_block", "minecraft:snow");
        alias("minecraft:snow", "minecraft:snow_layer");
        alias("minecraft:terracotta", "minecraft:hardened_clay");
        addBlockVariant("minecraft:short_grass", "minecraft:tallgrass", 1);
        addItemVariant("minecraft:short_grass", "minecraft:tallgrass", 1);
        addBlockVariant("minecraft:coarse_dirt", "minecraft:dirt", 1);
        addItemVariant("minecraft:coarse_dirt", "minecraft:dirt", 1);
        addBlockVariant("minecraft:podzol", "minecraft:dirt", 2);
        addItemVariant("minecraft:podzol", "minecraft:dirt", 2);
        BlockEntry melonBlock = blocks.get("minecraft:melon_block");
        if(melonBlock!=null)blocks.put("minecraft:melon", melonBlock);
        ItemEntry melonSlice = items.get("minecraft:melon");
        if(melonSlice!=null)items.put("minecraft:melon_slice", melonSlice);
        ItemEntry melonBlockItem = items.get("minecraft:melon_block");
        if(melonBlockItem!=null)items.put("minecraft:melon", melonBlockItem);
        for(int c = 0; c<COLORS.length; c++){
            String color = COLORS[c];
            addBlockVariant("minecraft:"+color+"_wool", "minecraft:wool", c);
            addItemVariant("minecraft:"+color+"_wool", "minecraft:wool", c);
            addBlockVariant("minecraft:"+color+"_stained_glass", "minecraft:stained_glass", c);
            addItemVariant("minecraft:"+color+"_stained_glass", "minecraft:stained_glass", c);
            addBlockVariant("minecraft:"+color+"_stained_glass_pane", "minecraft:stained_glass_pane", c);
            addItemVariant("minecraft:"+color+"_stained_glass_pane", "minecraft:stained_glass_pane", c);
            addBlockVariant("minecraft:"+color+"_terracotta", "minecraft:stained_hardened_clay", c);
            addItemVariant("minecraft:"+color+"_terracotta", "minecraft:stained_hardened_clay", c);
            addBlockVariant("minecraft:"+color+"_carpet", "minecraft:carpet", c);
            addItemVariant("minecraft:"+color+"_carpet", "minecraft:carpet", c);
        }
        for(int i = 0; i<WOODS.length; i++){
            String wood = WOODS[i];
            boolean second = i>=4;
            int sub = second ? i-4 : i;
            addBlockVariant("minecraft:"+wood+"_log", second ? "minecraft:log2" : "minecraft:log", sub);
            addItemVariant("minecraft:"+wood+"_log", second ? "minecraft:log2" : "minecraft:log", sub);
            addBlockVariant("minecraft:"+wood+"_leaves", second ? "minecraft:leaves2" : "minecraft:leaves", sub);
            addItemVariant("minecraft:"+wood+"_leaves", second ? "minecraft:leaves2" : "minecraft:leaves", sub);
            addBlockVariant("minecraft:"+wood+"_sapling", "minecraft:sapling", i);
            addItemVariant("minecraft:"+wood+"_sapling", "minecraft:sapling", i);
        }
    }
    private static void alias(String alias, String original){
        if(blocks.containsKey(original))blocks.put(alias, blocks.get(original));
        if(items.containsKey(original))items.put(alias, items.get(original));
    }
    private static void addBlockVariant(String name, String base, int meta){
        BlockEntry b = blocks.get(base);
        if(b!=null)blocks.put(name, new BlockEntry(b.block, meta, true));
    }
    private static void addItemVariant(String name, String base, int meta){
        ItemEntry it = items.get(base);
        if(it!=null)items.put(name, new ItemEntry(it.item, meta, true));
    }
    static String qualify(String value){
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.contains(":") ? lower : "minecraft:"+lower;
    }
    static BlockEntry block(String name){
        String base = name.contains("[") ? name.substring(0, name.indexOf('[')) : name;
        BlockEntry entry = blocks.get(qualify(base));
        if(entry==null)throw new IllegalArgumentException("Unknown block: "+name);
        int meta = entry.meta;
        if(name.contains("[")){
            String props = name.substring(name.indexOf('[')+1, name.endsWith("]") ? name.length()-1 : name.length());
            for(String prop : props.split(",")){
                String[] kv = prop.split("=", 2);
                if(kv.length==2 && kv[0].trim().equals("axis")){
                    String axis = kv[1].trim().toLowerCase(Locale.ROOT);
                    meta = (meta & 3) | (axis.equals("x") ? 4 : axis.equals("z") ? 8 : 0);
                }
            }
        }
        return new BlockEntry(entry.block, meta, entry.matchMeta);
    }
    static ItemEntry itemEntry(String name){
        ItemEntry entry = items.get(qualify(name));
        if(entry==null)throw new IllegalArgumentException("Unknown item: "+name);
        return entry;
    }
    static ItemStack item(String name){return itemEntry(name).create();}
    static String name(Block block, int meta){
        Object key = (Block.field_149771_c.func_177774_c(block)==null ? null : Block.field_149771_c.func_177774_c(block).toString()); String raw = key==null ? null : key.toString();
        if(raw==null)return "minecraft:air";
        String id = qualify(raw);
        if(id.equals("minecraft:log")){
            int t = meta & 3;
            return "minecraft:"+WOODS[t]+"_log";
        }
        if(id.equals("minecraft:log2")){
            int t = meta & 1;
            return "minecraft:"+WOODS[4+t]+"_log";
        }
        if(id.equals("minecraft:leaves")){
            int t = meta & 3;
            return "minecraft:"+WOODS[t]+"_leaves";
        }
        if(id.equals("minecraft:leaves2")){
            int t = meta & 1;
            return "minecraft:"+WOODS[4+t]+"_leaves";
        }
        if(id.equals("minecraft:sapling")){
            int t = meta & 7;
            if(t<WOODS.length)return "minecraft:"+WOODS[t]+"_sapling";
        }
        if(id.equals("minecraft:dirt")){
            if(meta==1)return "minecraft:coarse_dirt";
            if(meta==2)return "minecraft:podzol";
        }
        if(id.equals("minecraft:grass"))return "minecraft:grass_block";
        if(id.equals("minecraft:snow"))return "minecraft:snow_block";
        if(id.equals("minecraft:snow_layer"))return "minecraft:snow";
        if(id.equals("minecraft:hardened_clay"))return "minecraft:terracotta";
        if(id.equals("minecraft:melon_block"))return "minecraft:melon";
        if(id.equals("minecraft:tallgrass") && meta==1)return "minecraft:short_grass";
        if(id.equals("minecraft:wool") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_wool";
        if(id.equals("minecraft:stained_glass") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_stained_glass";
        if(id.equals("minecraft:stained_glass_pane") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_stained_glass_pane";
        if(id.equals("minecraft:stained_hardened_clay") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_terracotta";
        if(id.equals("minecraft:carpet") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_carpet";
        return id;
    }
    static String name(ItemStack stack){
        if(stack==null)return "minecraft:air";
        Item item = stack.func_77973_b();
        Object key = (Item.field_150901_e.func_177774_c(item)==null ? null : Item.field_150901_e.func_177774_c(item).toString()); String raw = key==null ? null : key.toString();
        if(raw==null)return "minecraft:air";
        String id = qualify(raw);
        int meta = stack.func_77952_i();
        if(id.equals("minecraft:log") && (meta & 3)<4)return "minecraft:"+WOODS[meta & 3]+"_log";
        if(id.equals("minecraft:log2") && (meta & 1)<2)return "minecraft:"+WOODS[4+(meta & 1)]+"_log";
        if(id.equals("minecraft:leaves") && (meta & 3)<4)return "minecraft:"+WOODS[meta & 3]+"_leaves";
        if(id.equals("minecraft:leaves2") && (meta & 1)<2)return "minecraft:"+WOODS[4+(meta & 1)]+"_leaves";
        if(id.equals("minecraft:sapling") && meta>=0 && meta<WOODS.length)return "minecraft:"+WOODS[meta]+"_sapling";
        if(id.equals("minecraft:dirt")){
            if(meta==1)return "minecraft:coarse_dirt";
            if(meta==2)return "minecraft:podzol";
        }
        if(id.equals("minecraft:grass"))return "minecraft:grass_block";
        if(id.equals("minecraft:snow"))return "minecraft:snow_block";
        if(id.equals("minecraft:snow_layer"))return "minecraft:snow";
        if(id.equals("minecraft:hardened_clay"))return "minecraft:terracotta";
        if(id.equals("minecraft:melon"))return "minecraft:melon_slice";
        if(id.equals("minecraft:melon_block"))return "minecraft:melon";
        if(id.equals("minecraft:tallgrass") && meta==1)return "minecraft:short_grass";
        if(id.equals("minecraft:wool") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_wool";
        if(id.equals("minecraft:stained_glass") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_stained_glass";
        if(id.equals("minecraft:stained_glass_pane") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_stained_glass_pane";
        if(id.equals("minecraft:stained_hardened_clay") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_terracotta";
        if(id.equals("minecraft:carpet") && meta>=0 && meta<16)return "minecraft:"+COLORS[meta]+"_carpet";
        return id;
    }
    static boolean isLog(Block block){
        Object key = (Block.field_149771_c.func_177774_c(block)==null ? null : Block.field_149771_c.func_177774_c(block).toString()); String raw = key==null ? null : key.toString();
        if(raw==null)return false;
        String id = qualify(raw);
        return id.equals("minecraft:log") || id.equals("minecraft:log2");
    }
    static boolean isLeaves(Block block){
        Object key = (Block.field_149771_c.func_177774_c(block)==null ? null : Block.field_149771_c.func_177774_c(block).toString()); String raw = key==null ? null : key.toString();
        if(raw==null)return false;
        String id = qualify(raw);
        return id.equals("minecraft:leaves") || id.equals("minecraft:leaves2");
    }
    static boolean isSapling(Block block){
        Object key = (Block.field_149771_c.func_177774_c(block)==null ? null : Block.field_149771_c.func_177774_c(block).toString()); String raw = key==null ? null : key.toString();
        return raw!=null && qualify(raw).equals("minecraft:sapling");
    }
    static int metaMask(Block block){
        if(isLog(block) || isLeaves(block))return 3;
        if(isSapling(block))return 7;
        return 15;
    }
    static String biomeId(BiomeGenBase biome){
        if(biome==null || biome.field_76791_y==null)return "minecraft:plains";
        String path = biome.field_76791_y.toLowerCase(Locale.ROOT)
                .replace("+", "_plus")
                .replace(' ', '_')
                .replaceAll("[^a-z0-9._/-]", "")
                .replaceAll("_+", "_");
        if(path.isEmpty())path = "biome_"+biome.field_76792_x;
        return "minecraft:"+path;
    }
    static String resolveBlock(Block block, int meta){
        return Identifiers.resolve(IdentifierType.BLOCK, name(block, meta));
    }
    private Forge18Materials(){}
}
