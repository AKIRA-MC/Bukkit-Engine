package fr.akiramc.bukkit.player.protocol.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.menu.guild.GuildInfoMenu;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.GuildMenuPacket;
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
