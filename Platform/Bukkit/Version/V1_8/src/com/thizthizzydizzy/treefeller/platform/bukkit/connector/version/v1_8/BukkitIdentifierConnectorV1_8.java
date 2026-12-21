package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_8;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitIdentifierConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitLegacyIdentifiers;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers.WoodVariant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.enchantments.Enchantment;
public class BukkitIdentifierConnectorV1_8 implements BukkitIdentifierConnector{
    @Override public String materialKey(Material material,boolean block){
        if(material==Material.AIR)return "minecraft:air";
        try{
            String craft=Bukkit.getServer().getClass().getPackage().getName();
            String version=craft.substring(craft.lastIndexOf('.')+1);
            Object value=Class.forName(craft+".util.CraftMagicNumbers").getMethod(block?"getBlock":"getItem",Material.class).invoke(null,material);
            if(value==null)return null;
            Object registry=Class.forName("net.minecraft.server."+version+"."+(block?"Block":"Item")).getField("REGISTRY").get(null);
            String keyMethod=version.startsWith("v1_8_")?"c":"b";
            Object key=registry.getClass().getMethod(keyMethod,Object.class).invoke(registry,value);
            return key==null?null:key.toString();
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot read legacy material key",ex);}
    }
    @Override public String dimensionKey(World world){return LegacyIdentifiers.dimension(world.getName(),Bukkit.getWorlds().get(0).getName(),world.getEnvironment()==World.Environment.NETHER?"the_nether":world.getEnvironment()==World.Environment.THE_END?"the_end":"overworld",world.getUID());}
    @Override public String biomeKey(Biome biome){return Identifiers.resolve(IdentifierType.BIOME,biome.name());}
    @Override public Map<String,Material> materialVariants(IdentifierType type){
        Map<String,Material> variants = new LinkedHashMap<>();
        LegacyIdentifiers.woodVariants().forEach((key,variant) -> {
            Material material=(Material)Identifiers.nativeValue(type,variant.nativeKey);
            if(material!=null)variants.put(key,material);
        });
        return variants;
    }
    @Override public WoodVariant woodVariant(String key){return LegacyIdentifiers.woodVariant(key);}
    @Override public void register(){
        for(Material material:Material.values()){
            String block=material.isBlock()?materialKey(material,true):null,item=materialKey(material,false);
            if(block!=null)Identifiers.register(IdentifierType.BLOCK,block,material,material.name(),material.name().replace('_',' '),Integer.toString(material.getId()));
            if(item!=null)Identifiers.register(IdentifierType.ITEM,item,material,material.name(),material.name().replace('_',' '),Integer.toString(material.getId()));
        }
        for(IdentifierType type : new IdentifierType[]{IdentifierType.BLOCK,IdentifierType.ITEM})
            materialVariants(type).forEach((key,material) -> Identifiers.registerVariant(type,key,material));
        for(Biome biome:Biome.values()){
            String key=Identifiers.qualify(biome.name());
            if(key!=null)Identifiers.register(IdentifierType.BIOME,key,biome,biome.name());
        }
        for(Enchantment enchantment:Enchantment.values()){
            String key=LegacyIdentifiers.enchantment(enchantment.getId());
            if(key==null)key=Identifiers.qualify(enchantment.getName());
            Identifiers.register(IdentifierType.ENCHANTMENT,key,enchantment,enchantment.getName());
        }
        for(World world:Bukkit.getWorlds()){String key=dimensionKey(world);Identifiers.register(IdentifierType.DIMENSION,key,key,world.getName());}
        BukkitLegacyIdentifiers.sounds();
        registerParticles();
    }
    protected void registerParticles(){
        try{
            String craft=Bukkit.getServer().getClass().getPackage().getName();
            String version=craft.substring(craft.lastIndexOf('.')+1);
            Class<?> type=Class.forName("net.minecraft.server."+version+".EnumParticle");
            for(Object particle:type.getEnumConstants()){
                String key=(String)type.getMethod("b").invoke(particle);
                Identifiers.register(IdentifierType.PARTICLE,key.replaceAll("_$",""),particle,((Enum<?>)particle).name(),key);
            }
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot read legacy particle keys",ex);}
    }
}
