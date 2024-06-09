package fr.akiramc.bukkit.protocol;

import fr.akiramc.shared.protocol.Packet;

import java.util.UUID;

/**
 * This packet is sent by a player to send a message to another player.
 */
public class MessageSendPacket implements Packet {
    private final UUID targetUniqueId;
    private final String message;

    /**
     * @param targetUniqueId The unique id of the player to send the message to.
     * @param message        The message to send.
     */
    public MessageSendPacket(UUID targetUniqueId, String message) {
        this.targetUniqueId = targetUniqueId;
        this.message = message;
    }

    /**
     * Get the unique id of the player to send the message to.
     *
     * @return The unique id of the player to send the message to.
     */
    public UUID getTargetUniqueId() {
        return targetUniqueId;
    }

    /**
     * Get the message to send.
     *
     * @return The message to send.
     */
    public String getMessage() {
        return message;
    }
}
