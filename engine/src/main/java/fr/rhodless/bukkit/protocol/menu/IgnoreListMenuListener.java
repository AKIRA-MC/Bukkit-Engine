package fr.rhodless.bukkit.protocol.menu;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.menu.impl.ignore.IgnoreListMenu;
import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.protocol.impl.IgnoreListMenuPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class IgnoreListMenuListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(IgnoreListMenuPacket packet) {
        UUID uniqueId = packet.getUniqueId();
        Player player = Bukkit.getPlayer(uniqueId);
        if (player == null) {
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(player, new IgnoreListMenu());
    }
}
