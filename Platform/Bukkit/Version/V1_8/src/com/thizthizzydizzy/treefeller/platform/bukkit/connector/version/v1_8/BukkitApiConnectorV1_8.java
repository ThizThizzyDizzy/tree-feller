package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_8;

import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitLegacyApiConnector;
import org.bukkit.craftbukkit.v1_8_R1.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;

public final class BukkitApiConnectorV1_8 extends BukkitLegacyApiConnector {
    @Override
    public void disableAI(LivingEntity entity) {
        ((CraftLivingEntity) entity).getHandle().getDataWatcher().watch(15, (byte) 1);
    }
}
