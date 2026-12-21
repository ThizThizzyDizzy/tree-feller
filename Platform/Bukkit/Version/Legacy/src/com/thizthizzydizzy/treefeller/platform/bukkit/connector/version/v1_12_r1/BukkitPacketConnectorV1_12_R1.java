package com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_12_r1;

import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import net.minecraft.server.v1_12_R1.ChatMessageType;
import net.minecraft.server.v1_12_R1.IChatBaseComponent;
import net.minecraft.server.v1_12_R1.PacketPlayOutChat;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.util.CraftChatMessage;
import org.bukkit.entity.Player;

public final class BukkitPacketConnectorV1_12_R1 implements BukkitPacketConnector {
    @Override
    public void actionbar(Player player, String text) {
        IChatBaseComponent component = CraftChatMessage.fromString(text)[0];
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(new PacketPlayOutChat(component, ChatMessageType.GAME_INFO));
    }
}
