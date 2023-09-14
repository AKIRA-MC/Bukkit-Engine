package fr.akiramc.bukkit.protocol;

import fr.akiramc.shared.protocol.Packet;

public class HostAnnouncePacket implements Packet {
    private final String serverId;

    public HostAnnouncePacket(String serverId) {
        this.serverId = serverId;
    }

    public String getServerId() {
        return serverId;
    }
}
