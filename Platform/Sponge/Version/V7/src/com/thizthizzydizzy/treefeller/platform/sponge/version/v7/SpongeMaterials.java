package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import org.spongepowered.api.data.type.LogAxes;
import org.spongepowered.api.data.type.ShrubTypes;
import org.spongepowered.api.data.type.DyeColor;
import org.spongepowered.api.data.type.DyeColors;
import org.spongepowered.api.data.type.DirtTypes;
import org.spongepowered.api.data.type.DirtType;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockType;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.data.type.TreeType;
import org.spongepowered.api.item.ItemType;
import org.spongepowered.api.item.inventory.ItemStack;
/** The API 7 registry predates flattened block and item identifiers. */
final class SpongeMaterials{
    static final Map<String,BlockState> blocks=new LinkedHashMap<>();
    static final Map<String,ItemStack> items=new LinkedHashMap<>();
    static void initialize(){
        for(BlockType type:Sponge.getRegistry().getAllOf(BlockType.class))blocks.put(name(type.getId()),type.getDefaultState());
        for(ItemType type:Sponge.getRegistry().getAllOf(ItemType.class))items.put(name(type.getId()),ItemStack.of(type));
        alias("grass_block","grass");alias("snow","snow_layer");
        blocks.put("short_grass",blocks.get("tallgrass").with(Keys.SHRUB_TYPE,ShrubTypes.TALL_GRASS).get());
        ItemStack grass=items.get("tallgrass").copy();grass.offer(Keys.SHRUB_TYPE,ShrubTypes.TALL_GRASS);items.put("short_grass",grass);
        blocks.put("melon",blocks.get("melon_block"));items.put("melon_slice",items.get("melon"));items.put("melon",items.get("melon_block"));
        alias("terracotta","hardened_clay");
        for(DirtType type:new DirtType[]{DirtTypes.COARSE_DIRT,DirtTypes.PODZOL}){
            String name=name(type.getId());blocks.put(name,blocks.get("dirt").with(Keys.DIRT_TYPE,type).get());
            ItemStack item=items.get("dirt").copy();item.offer(Keys.DIRT_TYPE,type);items.put(name,item);
        }
        for(DyeColor color:Sponge.getRegistry().getAllOf(DyeColor.class)){
            for(String type:new String[]{"wool","stained_glass","stained_glass_pane","stained_hardened_clay","concrete","concrete_powder","carpet"}){
                String modern=colored(type,color);
                blocks.put(modern,blocks.get(type).with(Keys.DYE_COLOR,color).get());
                ItemStack item=items.get(type).copy();item.offer(Keys.DYE_COLOR,color);items.put(modern,item);
            }
        }
        for(String wood:new String[]{"oak","spruce","birch","jungle","acacia","dark_oak"}){
            TreeType tree=Sponge.getRegistry().getType(TreeType.class,wood).get();
            String log=wood.equals("acacia")||wood.equals("dark_oak")?"log2":"log";
            String leaves=log.equals("log2")?"leaves2":"leaves";
            for(String[] pair:new String[][]{{"log",log},{"leaves",leaves},{"sapling","sapling"}}){
                BlockState state=blocks.get(pair[1]).with(Keys.TREE_TYPE,tree).get();
                blocks.put(wood+"_"+pair[0],state);
                ItemStack item=items.get(pair[1]).copy();item.offer(Keys.TREE_TYPE,tree);items.put(wood+"_"+pair[0],item);
            }
        }
    }
    private static String colored(String type,DyeColor color){
        switch(type){
            case "stained_hardened_clay":type="terracotta";break;
            case "wool":case "stained_glass":case "stained_glass_pane":case "concrete":case "concrete_powder":case "carpet":break;
            default:return null;
        }
        String name=name(color.getId());if(name.equals("silver"))name="light_gray";
        return name+"_"+type;
    }
    private static void alias(String alias,String original){blocks.put(alias,blocks.get(original));if(items.containsKey(original))items.put(alias,items.get(original));}
    static String name(String name){return name.toLowerCase(Locale.ROOT).replace("minecraft:","");}
    static String identifier(BlockState state){
        String semantic=name(state);
        return Identifiers.qualify(semantic.equals(name(state.getType().getDefaultState()))?state.getType().getId():semantic);
    }
    static String identifier(ItemStack stack){
        String semantic=name(stack);
        return Identifiers.qualify(semantic.equals(name(ItemStack.of(stack.getType())))?stack.getType().getId():semantic);
    }
    static BlockState block(String name){
        if(name.contains("[")){
            int start=name.indexOf('[');BlockState state=block(name.substring(0,start));
            for(String property:name.substring(start+1,name.length()-1).split(",")){
                String[] pair=property.split("=",2);
                if(pair[0].equals("axis"))state=state.with(Keys.LOG_AXIS,pair[1].equals("x")?LogAxes.X:pair[1].equals("z")?LogAxes.Z:LogAxes.Y).orElse(state);
                else throw new IllegalArgumentException("Unsupported API 7 block state: "+property);
            }
            return state;
        }
        BlockState result=name.contains(":")?(BlockState)Identifiers.nativeValue(IdentifierType.BLOCK,name):blocks.get(name(name));if(result==null)throw new IllegalArgumentException("Unknown block: "+name);return result;}
    static ItemStack item(String name){ItemStack result=name.contains(":")?(ItemStack)Identifiers.nativeValue(IdentifierType.ITEM,name):items.get(name(name));if(result==null)throw new IllegalArgumentException("Unknown item: "+name);return result.copy();}
    static String name(BlockState state){
        String type=name(state.getType().getId());
        if(type.equals("dirt"))return name(state.get(Keys.DIRT_TYPE).orElse(DirtTypes.DIRT).getId());
        String color=colored(type,state.get(Keys.DYE_COLOR).orElse(DyeColors.WHITE));if(color!=null)return color;
        if(type.equals("hardened_clay"))return "terracotta";
        if(type.equals("melon_block"))return "melon";
        if(type.equals("grass"))return "grass_block";
        if(type.equals("snow_layer"))return "snow";
        if(type.equals("tallgrass")&&state.get(Keys.SHRUB_TYPE).orElse(ShrubTypes.DEAD_BUSH).equals(ShrubTypes.TALL_GRASS))return "short_grass";
        if(type.equals("log")||type.equals("log2")||type.equals("leaves")||type.equals("leaves2")||type.equals("sapling"))
            return name(state.get(Keys.TREE_TYPE).get().getId())+"_"+(type.startsWith("log")?"log":type.startsWith("leaves")?"leaves":"sapling");
        return type;
    }
    static String name(ItemStack stack){
        String type=name(stack.getType().getId());
        if(type.equals("dirt"))return name(stack.get(Keys.DIRT_TYPE).orElse(DirtTypes.DIRT).getId());
        String color=colored(type,stack.get(Keys.DYE_COLOR).orElse(DyeColors.WHITE));if(color!=null)return color;
        if(type.equals("hardened_clay"))return "terracotta";
        if(type.equals("tallgrass")&&stack.get(Keys.SHRUB_TYPE).orElse(ShrubTypes.DEAD_BUSH).equals(ShrubTypes.TALL_GRASS))return "short_grass";
        if(type.equals("grass"))return "grass_block";
        if(type.equals("melon"))return "melon_slice";
        if(type.equals("melon_block"))return "melon";
        if((type.equals("log")||type.equals("log2")||type.equals("leaves")||type.equals("leaves2")||type.equals("sapling"))&&stack.get(Keys.TREE_TYPE).isPresent())
            return name(stack.get(Keys.TREE_TYPE).get().getId())+"_"+(type.startsWith("log")?"log":type.startsWith("leaves")?"leaves":"sapling");
        return type;
    }
    private SpongeMaterials(){}
}
