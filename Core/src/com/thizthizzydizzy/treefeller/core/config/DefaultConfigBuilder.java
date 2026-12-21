package com.thizthizzydizzy.treefeller.core.config;
import com.thizthizzydizzy.treefeller.core.config.structure.ToolConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.general.SimpleDirection;
import com.thizthizzydizzy.treefeller.core.config.structure.section.DetectionConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.detection.DecorationConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.SaplingConfiguration;
import java.util.ArrayList;
import java.util.Map;
public class DefaultConfigBuilder{
    /** Definitions are keyed by lowercase material names supplied by the platform. */
    public static void build(TreeFellerConfiguration config, Map<String, IBlockDefinition> blocks,
            Map<String, IItemDefinition> items){
        ArrayList<ToolConfiguration> tools = new ArrayList<>();
        ArrayList<TreeConfiguration> trees = new ArrayList<>();
        for(Map.Entry<String, IItemDefinition> entry : items.entrySet()){
            if(entry.getKey().endsWith("_axe")){
                ToolConfiguration tool = new ToolConfiguration();
                tool.item = entry.getValue();
                tools.add(tool);
            }
        }
        for(Map.Entry<String, IBlockDefinition> entry : blocks.entrySet()){
            String name = entry.getKey();
            if(!name.endsWith("_log")||name.startsWith("stripped"))continue;
            String wood = name.substring(0, name.length()-4);
            String leafName = wood+"_leaves";
            ArrayList<IBlockDefinition> leaves = new ArrayList<>();
            IBlockDefinition standardLeaves = blocks.get(leafName);
            if(standardLeaves!=null){
                leaves.add(standardLeaves);
            }else{
                // Some woods have only colored leaves, e.g. red_poplar_leaves.
                // Prefer an exact match so oak does not also use pale_oak_leaves.
                for(Map.Entry<String, IBlockDefinition> leaf : blocks.entrySet()){
                    if(leaf.getKey().endsWith("_"+leafName))leaves.add(leaf.getValue());
                }
            }
            // Do not infer a tree when the platform has no corresponding foliage.
            if(leaves.isEmpty())continue;
            TreeConfiguration tree = new TreeConfiguration();
            tree.trunk = new IBlockDefinition[]{entry.getValue()};
            IBlockDefinition roots = blocks.get(wood+"_roots");
            if(roots!=null){
                tree.roots = new IBlockDefinition[]{roots};
                leaves.add(roots);
                tree.detection = new DetectionConfiguration();
                tree.detection.max_leaf_distance_from_top = 4096;
                tree.detection.leaf_detect_range = config.global.detection.root_distance;
            }
            String saplingName=wood.equals("mangrove")?"mangrove_propagule":wood+"_sapling";
            if(blocks.containsKey(saplingName)&&items.containsKey(saplingName)){
                SaplingConfiguration sapling=new SaplingConfiguration();
                sapling.block=blocks.get(saplingName);
                sapling.item=items.get(saplingName);
                tree.saplings=new SaplingConfiguration[]{sapling};
            }
            if(wood.equals("spruce")||wood.equals("jungle")||wood.equals("dark_oak")||wood.equals("pale_oak"))tree.max_saplings=4;
            for(IBlockDefinition leaf : leaves){
                if(leaf instanceof BlockDefinition)
                    ((BlockDefinition)leaf).persistent=false;
            }
            tree.leaves = leaves.toArray(new IBlockDefinition[0]);
            trees.add(tree);
        }
        ArrayList<IBlockDefinition> grasses=new ArrayList<>();
        for(String soil : new String[]{"dirt","grass_block","podzol"})if(blocks.containsKey(soil))grasses.add(blocks.get(soil));
        config.global.result.sapling_replant.grasses=grasses.toArray(new IBlockDefinition[0]);
        config.tools = tools.toArray(new ToolConfiguration[0]);
        config.trees = trees.toArray(new TreeConfiguration[0]);
        // Pre-flattening registries call thin snow snow_layer.
        IBlockDefinition snowLayer=blocks.get("snow_layer");
        if(snowLayer==null)snowLayer=blocks.get("snow");
        ArrayList<IBlockDefinition> overrideable=new ArrayList<>();
        for(String name : new String[]{
            "air", "cave_air", "void_air", "water", "flowing_water", "bubble_column", "lava", "flowing_lava",
            "fire", "soul_fire", "short_grass", "tall_grass", "short_dry_grass", "tall_dry_grass",
            "fern", "large_fern", "dead_bush", "bush", "red_shrub", "leaf_litter", "seagrass", "tall_seagrass",
            "vine", "glow_lichen", "sculk_vein", "resin_clump", "hanging_roots", "crimson_roots", "warped_roots",
            "nether_sprouts", "tallgrass", "deadbush"
        }){
            IBlockDefinition block=blocks.get(name);
            if(block!=null)overrideable.add(block);
        }
        // Between flattening and the short_grass rename, grass and grass_block were distinct.
        if(!blocks.containsKey("short_grass")&&!blocks.containsKey("tallgrass")&&blocks.containsKey("grass_block")){
            IBlockDefinition shortGrass=blocks.get("grass");
            if(shortGrass!=null)overrideable.add(shortGrass);
        }
        if(snowLayer!=null)overrideable.add(snowLayer);
        config.global.result.overrideable_blocks=overrideable.toArray(new IBlockDefinition[0]);
        config.global.detection.decorations = new DecorationConfiguration[]{
            new DecorationConfiguration(SimpleDirection.UP, false, snowLayer),
            new DecorationConfiguration(SimpleDirection.SIDE_AND_DOWN, true, blocks.get("vine")),
            new DecorationConfiguration(SimpleDirection.SIDE, false, blocks.get("cocoa"))
        };
    }
}
