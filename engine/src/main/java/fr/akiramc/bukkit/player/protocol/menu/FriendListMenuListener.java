package fr.akiramc.bukkit.player.protocol.menu;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.menu.friend.FriendRequestsMenu;
import fr.akiramc.bukkit.player.menu.friend.FriendsMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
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

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        boolean requests = packet.isRequests();
        if (requests) {
            bukkitEngine.getMenuHandler().openMenu(player, new FriendsMenu(null, profile));
        } else {
            bukkitEngine.getMenuHandler().openMenu(player, new FriendRequestsMenu(null, profile));
        }
    }
}
