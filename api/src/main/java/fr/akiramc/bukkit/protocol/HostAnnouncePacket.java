package fr.akiramc.bukkit.protocol;

import fr.akiramc.shared.protocol.Packet;

/**
 * This packet is sent by the host server to announce it on the lobbies.
 */
public class HostAnnouncePacket implements Packet {
    private final String serverId;

    /**
     * @param serverId The server ID.
     */
    public HostAnnouncePacket(String serverId) {
        this.serverId = serverId;
    }

    /**
     * Get the server ID.
     *
     * @return The server ID.
     */
    public String getServerId() {
        return serverId;
    }
}
