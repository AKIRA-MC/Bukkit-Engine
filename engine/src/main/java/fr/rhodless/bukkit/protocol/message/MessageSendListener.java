package fr.rhodless.bukkit.protocol.message;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.protocol.MessageSendPacket;
import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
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
