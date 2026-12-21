package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_8_r3;

import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftChatMessage;
import org.bukkit.entity.Player;

public final class BukkitPacketConnectorV1_8_R3 implements BukkitPacketConnector {
    @Override
    public void actionbar(Player player, String text) {
        IChatBaseComponent component = CraftChatMessage.fromString(text)[0];
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(new PacketPlayOutChat(component, (byte) 2));
    }
}
