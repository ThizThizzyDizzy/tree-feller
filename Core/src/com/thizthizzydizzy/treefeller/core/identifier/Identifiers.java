package com.thizthizzydizzy.treefeller.core.identifier;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
/** Canonical names and platform aliases; native modules only supply registry entries. */
public final class Identifiers{
    private static final Map<IdentifierType,Registry> registries=new ConcurrentHashMap<>();
    private Identifiers(){}
    public static void clear(){registries.clear();}
    private static Registry registry(IdentifierType type){return registries.computeIfAbsent(type,key -> new Registry());}
    public static String qualify(String input){
        if(input==null)return null;
        String value=input.trim();int state=value.indexOf('[');
        String suffix=state<0?"":value.substring(state);
        String name=(state<0?value:value.substring(0,state)).toLowerCase(Locale.ROOT);
        if(!name.contains(":"))name="minecraft:"+name;
        if(!name.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid Minecraft identifier: "+input);
        return name+suffix;
    }
    public static String resolve(IdentifierType type,String input){
        if(input==null)return null;
        Registry registry=registry(type);
        if(type==IdentifierType.DIMENSION)return dimension(registry,input);
        String value=input.trim();int state=value.indexOf('[');
        String suffix=state<0?"":value.substring(state);
        String base=state<0?value:value.substring(0,state);
        String canonical;
        try{canonical=qualify(base);}catch(IllegalArgumentException ex){canonical=null;}
        String mapped=base.indexOf(':')<0&&!base.equals(base.toLowerCase(Locale.ROOT))?registry.exactAliases.get(base):null;
        if(mapped==null&&canonical!=null&&registry.values.containsKey(canonical))mapped=canonical;
        if(mapped==null&&base.indexOf(':')<0)mapped=registry.exactAliases.get(base);
        if(mapped==null)mapped=registry.aliases.get(base.toLowerCase(Locale.ROOT));
        if(mapped==null&&base.regionMatches(true,0,"minecraft:",0,10))mapped=registry.aliases.get(base.substring(10).toLowerCase(Locale.ROOT));
        return (mapped==null?qualify(base):mapped)+suffix;
    }
    private static String dimension(Registry registry,String input){
        boolean bare=input.indexOf(':')<0;
        String nativeKey=bare?registry.exactAliases.get(input):null;
        if(nativeKey!=null)return nativeKey;
        String value=input.trim(),canonical=null;
        try{if(value.indexOf('[')<0)canonical=qualify(value);}catch(IllegalArgumentException ex){}
        if(canonical!=null&&registry.values.containsKey(canonical))return canonical;
        nativeKey=registry.exactAliases.get(input);
        if(nativeKey==null&&canonical!=null)nativeKey=registry.exactAliases.get(canonical);
        if(nativeKey!=null)return nativeKey;
        // Preserve native spelling until a later-loaded world supplies its actual key.
        if(bare)return input;
        if(canonical==null)throw new IllegalArgumentException("Invalid Minecraft identifier: "+input);
        return canonical;
    }
    public static void register(IdentifierType type,String identifier,Object nativeValue,String... aliases){
        Registry registry=registry(type);String key=qualify(identifier);
        registry.aliases.put(key,key);
        registry.nativeNames.put(key,identifier);
        if(nativeValue!=null){registry.values.put(key,nativeValue);registry.names.put(nativeValue,key);}
        for(String alias:aliases)if(alias!=null){registry.exactAliases.put(alias,key);registry.aliases.put(alias.toLowerCase(Locale.ROOT),key);}
    }
    /** Register a state-specific identifier without changing the name of its shared native value. */
    public static void registerVariant(IdentifierType type,String identifier,Object nativeValue){
        registry(type).values.put(qualify(identifier),nativeValue);
    }
    public static Object nativeValue(IdentifierType type,String identifier){
        if(identifier==null)return null;
        Registry registry=registry(type);
        Object value=registry.values.get(identifier);
        return value!=null?value:registry.values.get(resolve(type,identifier));
    }
    /** Original registry spelling, including case used by pre-resource-key protocols. */
    public static String nativeName(IdentifierType type,String identifier){
        String key=resolve(type,identifier);
        return key==null?null:registry(type).nativeNames.getOrDefault(key,key);
    }
    public static void alias(IdentifierType type,String alias,String... alternatives){
        Registry registry=registry(type);
        for(String alternative:alternatives){
            String key=resolve(type,alternative);
            if(key!=null&&registry.values.containsKey(key)){registry.aliases.put(alias.toLowerCase(Locale.ROOT),key);return;}
        }
    }
    /** Resolve aliases again when matching: worlds may become available after config loading. */
    public static boolean matches(IdentifierType type,DualList<String> names,String identifier){
        String value=resolve(type,identifier);
        if(names.whitelist!=null){
            boolean found=false;
            for(String entry:names.whitelist)if(Objects.equals(resolve(type,entry),value)){found=true;break;}
            if(!found)return false;
        }
        if(names.blacklist!=null)for(String entry:names.blacklist)if(Objects.equals(resolve(type,entry),value))return false;
        return true;
    }
    /** Historical effect spellings accepted before resource identifiers were canonical. */
    public static void registerEffectAliases(){
        alias(IdentifierType.PARTICLE,"REDSTONE","dust","redstone_dust","reddust");
        alias(IdentifierType.PARTICLE,"ITEM_CRACK","item","item_crack","iconcrack");
        alias(IdentifierType.PARTICLE,"BLOCK_CRACK","block","block_crack","blockcrack");
        alias(IdentifierType.PARTICLE,"BLOCK_DUST","block","block_dust","blockdust");
        alias(IdentifierType.PARTICLE,"SNOWBALL","item_snowball","snowball","snowballpoof");
        alias(IdentifierType.PARTICLE,"SNOW_SHOVEL","item_snowball","snow_shovel","snowshovel");
        alias(IdentifierType.PARTICLE,"SLIME","item_slime","slime");
        alias(IdentifierType.PARTICLE,"DRIP_WATER","dripping_water","drip_water","dripwater");
        alias(IdentifierType.PARTICLE,"DRIP_LAVA","dripping_lava","drip_lava","driplava");
        alias(IdentifierType.PARTICLE,"WATER_DROP","rain","water_drop","droplet");
        alias(IdentifierType.PARTICLE,"EXPLOSION_NORMAL","poof");
        alias(IdentifierType.PARTICLE,"EXPLOSION_LARGE","explosion");
        alias(IdentifierType.PARTICLE,"EXPLOSION_HUGE","explosion_emitter");
        alias(IdentifierType.PARTICLE,"SMOKE_NORMAL","smoke");
        alias(IdentifierType.PARTICLE,"SMOKE_LARGE","large_smoke");
        alias(IdentifierType.PARTICLE,"FIREWORKS_SPARK","firework");
        alias(IdentifierType.PARTICLE,"WATER_BUBBLE","bubble");
        alias(IdentifierType.PARTICLE,"WATER_SPLASH","splash");
        alias(IdentifierType.PARTICLE,"WATER_WAKE","fishing");
        alias(IdentifierType.PARTICLE,"VILLAGER_HAPPY","happy_villager");
        alias(IdentifierType.PARTICLE,"VILLAGER_ANGRY","angry_villager");
        alias(IdentifierType.PARTICLE,"ENCHANTMENT_TABLE","enchant");
        alias(IdentifierType.PARTICLE,"CRIT_MAGIC","enchanted_hit");
        alias(IdentifierType.PARTICLE,"SPELL","effect");
        alias(IdentifierType.PARTICLE,"SPELL_INSTANT","instant_effect");
        alias(IdentifierType.PARTICLE,"SPELL_WITCH","witch");
        alias(IdentifierType.PARTICLE,"TOWN_AURA","mycelium");
    }
    public static String name(IdentifierType type,Object nativeValue){
        String name=nativeValue==null?null:registry(type).names.get(nativeValue);
        if(name==null)throw new IllegalArgumentException("Unregistered "+type+" value: "+nativeValue);
        return name;
    }
    /** Copy annotated string collections so writing does not mutate the running configuration. */
    public static Object normalize(IdentifierType type,Object value){return normalize(type,value,false);}
    /** Keep bare world-name provenance until lookup; an exact native name can appear later. */
    public static Object read(IdentifierType type,Object value){return normalize(type,value,true);}
    private static Object normalize(IdentifierType type,Object value,boolean reading){
        if(value==null)return null;
        if(value instanceof String){
            String input=(String)value;
            if(reading&&type==IdentifierType.DIMENSION&&input.indexOf(':')<0)return input;
            return resolve(type,input);
        }
        if(value instanceof DualList){
            DualList<?> source=(DualList<?>)value;DualList<Object> result=new DualList<>();
            result.whitelist=(Object[])normalize(type,source.whitelist,reading);
            result.blacklist=(Object[])normalize(type,source.blacklist,reading);return result;
        }
        if(value.getClass().isArray()){
            Object result=Array.newInstance(value.getClass().getComponentType(),Array.getLength(value));
            for(int i=0;i<Array.getLength(value);i++)Array.set(result,i,normalize(type,Array.get(value,i),reading));
            return result;
        }
        if(value instanceof List){List<Object> result=new ArrayList<>();for(Object entry:(List<?>)value)result.add(normalize(type,entry,reading));return result;}
        if(value instanceof Map){Map<Object,Object> result=new LinkedHashMap<>();((Map<?,?>)value).forEach((key,entry) -> result.put(key,normalize(type,entry,reading)));return result;}
        throw new IllegalArgumentException("Identifier field must contain resource names, got "+value.getClass().getName());
    }
    private static final class Registry{
        final Map<String,String> aliases=new ConcurrentHashMap<>();
        final Map<String,String> nativeNames=new ConcurrentHashMap<>();
        final Map<String,String> exactAliases=new ConcurrentHashMap<>();
        final Map<String,Object> values=new ConcurrentHashMap<>();
        final Map<Object,String> names=new ConcurrentHashMap<>();
    }
}
