package com.thizthizzydizzy.treefeller.platform.bukkit.connector;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
/** Registry-key access, selected independently of other Bukkit API changes. */
public interface BukkitIdentifierConnector{
    void register();
    String materialKey(Material material,boolean block);
    String dimensionKey(World world);
    String biomeKey(Biome biome);
}
