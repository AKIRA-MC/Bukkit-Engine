package fr.akiramc.bukkit.player.protocol.menu;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.menu.ranks.GrantsMenu;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.GrantListMenuPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class GrantListMenuListener implements PacketListener {

    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(GrantListMenuPacket packet) {
        UUID uniqueId = packet.getPlayerUniqueId();
        String targetName = packet.getTargetName();

        Player player = Bukkit.getPlayer(uniqueId);

        if (player == null) {
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(player, new GrantsMenu(targetName));
    }

}
