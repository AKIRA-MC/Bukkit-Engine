package fr.rhodless.bukkit.protocol.menu;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.menu.impl.guild.GuildInfoMenu;
import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.protocol.impl.GuildMenuPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class GuildMenuListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(GuildMenuPacket packet) {
        UUID uniqueId = packet.getPlayerUniqueId();
        Player player = bukkitEngine.getServer().getPlayer(uniqueId);

        if (player != null) {
            BukkitAPI.getMenuHandler().openMenu(player, new GuildInfoMenu(packet.getClientGuild()));
        }
    }
}
