package fr.akiramc.bukkit.protocol.link;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.SitUtil;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.packets.link.ProfileLinkPacket;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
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
            player.sendMessage(CC.prefix("§fVous avez lié votre compte Minecraft avec le compte Discord §6@§e" + discordTag + "§f."));

            SitUtil.sit(player, false);
            Title.sendTitle(player, 0, 10, 0, "", "");
        }
    }
}
