package fr.akiramc.bukkit.server.shop;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.rank.shop.packet.PurchasePacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class PurchaseListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(PurchasePacket packet) {
        UUID profileId = packet.getProfileId();
        Player player = Bukkit.getPlayer(profileId);

        if (player != null) {
            player.sendMessage(CC.translate(player, "shop_purchase"));
        }
    }
}
