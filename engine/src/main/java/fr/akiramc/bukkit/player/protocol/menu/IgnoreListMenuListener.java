package fr.akiramc.bukkit.player.protocol.menu;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.menu.ignore.IgnoreListMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.IgnoreListMenuPacket;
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
        Profile profile = API.getProfileHandler().getProfile(uniqueId);

        bukkitEngine.getMenuHandler().openMenu(player, new IgnoreListMenu(profile.getGuild()));
    }
}
