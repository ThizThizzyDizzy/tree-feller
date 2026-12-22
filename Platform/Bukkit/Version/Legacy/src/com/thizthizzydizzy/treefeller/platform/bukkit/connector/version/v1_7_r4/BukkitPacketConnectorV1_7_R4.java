package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_7_r4;

import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import org.bukkit.entity.Player;

public final class BukkitPacketConnectorV1_7_R4 implements BukkitPacketConnector {
    @Override
    public void actionbar(Player player, String text) {
        // Minecraft 1.7 has no action bar.
    }
}
