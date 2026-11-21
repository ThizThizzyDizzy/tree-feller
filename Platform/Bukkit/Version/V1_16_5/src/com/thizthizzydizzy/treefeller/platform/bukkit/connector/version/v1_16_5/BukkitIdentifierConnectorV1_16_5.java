package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_16_5;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitIdentifierConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitLegacyIdentifiers;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.enchantments.Enchantment;
public final class BukkitIdentifierConnectorV1_16_5 implements BukkitIdentifierConnector{
    @Override public String materialKey(Material material,boolean block){
        if(material.isLegacy()||(block?!material.isBlock():!material.isItem()&&material!=Material.AIR))return null;
        return material.getKey().toString();
    }
    @Override public String dimensionKey(World world){return LegacyIdentifiers.dimension(world.getName(),Bukkit.getWorlds().get(0).getName(),world.getEnvironment()==World.Environment.NETHER?"the_nether":world.getEnvironment()==World.Environment.THE_END?"the_end":"overworld",world.getUID());}
    @Override public String biomeKey(Biome biome){return (biome.name().equals("CUSTOM")?Identifiers.qualify("custom"):biome.getKey().toString());}
    @Override public void register(){
        for(Material material:Material.values()){
            String block=material.isBlock()?materialKey(material,true):null,item=materialKey(material,false);
            if(block!=null)Identifiers.register(IdentifierType.BLOCK,block,material,material.name(),material.name().replace('_',' '));
            if(item!=null)Identifiers.register(IdentifierType.ITEM,item,material,material.name(),material.name().replace('_',' '));
        }
        for(Biome biome:Biome.values()){
            String key=biome.name().equals("CUSTOM")?null:biome.getKey().toString();
            if(key!=null)Identifiers.register(IdentifierType.BIOME,key,biome,biome.name());
        }
        for(Enchantment enchantment:Enchantment.values()){
            String key=enchantment.getKey().toString();
            if(key!=null)Identifiers.register(IdentifierType.ENCHANTMENT,key,enchantment,enchantment.getName());
        }
        for(World world:Bukkit.getWorlds()){String key=dimensionKey(world);Identifiers.register(IdentifierType.DIMENSION,key,key,world.getName());}
        for(Sound sound:Sound.values())Identifiers.register(IdentifierType.SOUND,sound.getKey().toString(),sound,sound.name());
        BukkitLegacyIdentifiers.particles();
    }
}
