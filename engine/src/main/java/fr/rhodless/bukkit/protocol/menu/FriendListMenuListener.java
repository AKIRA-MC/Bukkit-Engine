package fr.rhodless.bukkit.protocol.menu;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.menu.impl.friend.FriendsMenu;
import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.protocol.impl.FriendListMenuPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class FriendListMenuListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(FriendListMenuPacket packet) {
        UUID uniqueId = packet.getUniqueId();
        Player player = Bukkit.getPlayer(uniqueId);
        if (player == null) {
            return;
        }

        boolean requests = packet.isRequests();
        bukkitEngine.getMenuHandler().openMenu(player, new FriendsMenu(requests));
    }
}
