package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_9_r2;

import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitLegacyApiConnector;
import org.bukkit.entity.LivingEntity;

public final class BukkitApiConnectorV1_9_R2 extends BukkitLegacyApiConnector {
    @Override
    public void disableAI(LivingEntity entity) {
        entity.setAI(false);
    }
}
