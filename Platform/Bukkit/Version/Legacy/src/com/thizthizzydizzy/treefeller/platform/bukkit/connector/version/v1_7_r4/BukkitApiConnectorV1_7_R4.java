package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_7_r4;

import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitLegacyApiConnector;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.entity.LivingEntity;

public final class BukkitApiConnectorV1_7_R4 extends BukkitLegacyApiConnector {
    @Override
    public void disableAI(LivingEntity entity) {
        throw new UnsupportedOperationException("This Bukkit version has no entity AI toggle");
    }

    @Override
    public void hideMenuTooltips(ItemMeta meta, boolean glint) {
    }
}
