package fr.akiramc.bukkit.protocol.message;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class MessageSendListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @IncomingPacketHandler
    public void onReceive(MessageSendPacket packet) {
        UUID targetUniqueId = packet.getTargetUniqueId();
        String message = packet.getMessage();

        Player target = Bukkit.getPlayer(targetUniqueId).getPlayer();
        if (target == null) {
            return;
        }

        target.sendMessage(message);
    }
}
