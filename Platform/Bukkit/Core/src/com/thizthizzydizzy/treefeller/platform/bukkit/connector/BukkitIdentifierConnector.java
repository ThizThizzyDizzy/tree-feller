package com.thizthizzydizzy.treefeller.platform.bukkit.connector;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers.WoodVariant;
import java.util.Collections;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
/** Registry-key access, selected independently of other Bukkit API changes. */
public interface BukkitIdentifierConnector{
    void register();
    String materialKey(Material material,boolean block);
    default Map<String,Material> materialVariants(IdentifierType type){return Collections.emptyMap();}
    default WoodVariant woodVariant(String key){return null;}
    String dimensionKey(World world);
    String biomeKey(Biome biome);
}
