package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_7_r4;

import com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_8.BukkitIdentifierConnectorV1_8;
import net.minecraft.server.v1_7_R4.Block;
import net.minecraft.server.v1_7_R4.Item;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_7_R4.util.CraftMagicNumbers;

public final class BukkitIdentifierConnectorV1_7_R4 extends BukkitIdentifierConnectorV1_8 {
    @Override
    public String materialKey(Material material, boolean block) {
        if (material == Material.AIR) return "minecraft:air";
        return block ? Block.REGISTRY.c(CraftMagicNumbers.getBlock(material))
                     : Item.REGISTRY.c(CraftMagicNumbers.getItem(material));
    }

    @Override
    protected void registerParticles() {
        // This revision sends string particle names and has no EnumParticle registry.
    }
}
