package com.thizthizzydizzy.treefeller.core.identifier;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
/** Resource names for registries that older Minecraft releases represented numerically. */
public final class LegacyIdentifiers{
    private static final Map<String, WoodVariant> WOOD_VARIANTS;
    static{
        Map<String, WoodVariant> variants = new LinkedHashMap<>();
        String[] woods = {"oak","spruce","birch","jungle","acacia","dark_oak"};
        for(int i=0;i<woods.length;i++){
            String family = i<4?"":"2";
            variants.put("minecraft:"+woods[i]+"_log",new WoodVariant("minecraft:log"+family,i&3,3));
            variants.put("minecraft:"+woods[i]+"_leaves",new WoodVariant("minecraft:leaves"+family,i&3,3));
            variants.put("minecraft:"+woods[i]+"_sapling",new WoodVariant("minecraft:sapling",i,7));
        }
        WOOD_VARIANTS=Collections.unmodifiableMap(variants);
    }
    private LegacyIdentifiers(){}
    public static Map<String, WoodVariant> woodVariants(){return WOOD_VARIANTS;}
    public static WoodVariant woodVariant(String key){return WOOD_VARIANTS.get(key);}
    public static final class WoodVariant{
        public final String nativeKey;
        public final int data;
        private final int mask;
        private WoodVariant(String nativeKey,int data,int mask){
            this.nativeKey=nativeKey;
            this.data=data;
            this.mask=mask;
        }
        public boolean matches(int value){return (value&mask)==data;}
        public int apply(int value){return (value&~mask)|data;}
    }
    public static String enchantment(int id){
        switch(id){
            case 0:return "minecraft:protection";case 1:return "minecraft:fire_protection";
            case 2:return "minecraft:feather_falling";case 3:return "minecraft:blast_protection";
            case 4:return "minecraft:projectile_protection";case 5:return "minecraft:respiration";
            case 6:return "minecraft:aqua_affinity";case 7:return "minecraft:thorns";
            case 8:return "minecraft:depth_strider";case 9:return "minecraft:frost_walker";
            case 10:return "minecraft:binding_curse";case 16:return "minecraft:sharpness";
            case 17:return "minecraft:smite";case 18:return "minecraft:bane_of_arthropods";
            case 19:return "minecraft:knockback";case 20:return "minecraft:fire_aspect";
            case 21:return "minecraft:looting";case 22:return "minecraft:sweeping";
            case 32:return "minecraft:efficiency";case 33:return "minecraft:silk_touch";
            case 34:return "minecraft:unbreaking";case 35:return "minecraft:fortune";
            case 48:return "minecraft:power";case 49:return "minecraft:punch";
            case 50:return "minecraft:flame";case 51:return "minecraft:infinity";
            case 61:return "minecraft:luck_of_the_sea";case 62:return "minecraft:lure";
            case 70:return "minecraft:mending";case 71:return "minecraft:vanishing_curse";
            default:return null;
        }
    }
    public static String dimension(String world,String primary,String type,UUID id){
        String key=Identifiers.qualify(type);
        if(world.equals(primary))return key;
        if(world.equals(primary+"_nether")&&(key.equals("minecraft:the_nether")||key.equals("minecraft:nether")))return key;
        if(world.equals(primary+"_the_end")&&(key.equals("minecraft:the_end")||key.equals("minecraft:end")))return key;
        return customDimension(world,id);
    }
    public static String customDimension(String world,UUID id){
        return Identifiers.qualify(world.replaceAll("[^A-Za-z0-9_./-]","_")+"_"+id);
    }
}
