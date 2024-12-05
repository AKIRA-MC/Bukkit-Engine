package fr.akiramc.bukkit.player.protocol.queue;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.bukkit.queue.ClientQueueHandler;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class QueueProtocolListener implements PacketListener {
    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onQueueUpdate(QueueUpdatePacket packet) {
        queueHandler.getQueueMap().clear();

        packet.getGameServerQueues().forEach(queue -> queueHandler.getQueueMap().put(queue.getId(), queue));
        packet.getHostServerQueues().forEach(queue -> queueHandler.getQueueMap().put(queue.getId(), queue));
    }
}
