package fr.akiramc.bukkit.player.protocol;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.link.ProfileLinkPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileLinkListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(ProfileLinkPacket packet) {
        UUID playerId = packet.getPlayerId();
        String discordTag = packet.getDiscordTag();

        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
            player.sendMessage();
            player.sendMessage(" §8» §9§lCompte Discord lié avec succès !");
            player.sendMessage();
            player.sendMessage("  §7■ §eCompte: §b@" + discordTag);
            player.sendMessage(" §f[§a?§f] §aVous pouvez accéder au reste du serveur.");
            player.sendMessage();
            player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");

            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);

            SitUtil.sit(player, false);
            Title.sendTitle(player, 0, 10, 0, "", "");
        }
    }
}
