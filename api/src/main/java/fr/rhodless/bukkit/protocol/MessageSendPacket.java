package fr.rhodless.bukkit.protocol;

import fr.rhodless.shared.protocol.Packet;

import java.util.UUID;

public class MessageSendPacket implements Packet {
    private final UUID targetUniqueId;
    private final String message;

    public MessageSendPacket(UUID targetUniqueId, String message) {
        this.targetUniqueId = targetUniqueId;
        this.message = message;
    }

    public UUID getTargetUniqueId() {
        return targetUniqueId;
    }

    public String getMessage() {
        return message;
    }
}
