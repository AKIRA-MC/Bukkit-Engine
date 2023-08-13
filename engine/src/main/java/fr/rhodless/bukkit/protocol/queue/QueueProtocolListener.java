package fr.rhodless.bukkit.protocol.queue;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.server.bukkit.queue.ClientQueueHandler;
import fr.rhodless.shared.server.protocol.queue.QueueUpdatePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class QueueProtocolListener implements PacketListener {
    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onQueueUpdate(QueueUpdatePacket packet) {
        queueHandler.getQueueMap().clear();

        packet.getGameServerQueues().forEach(queue -> queueHandler.getQueueMap().put(queue.getId(), queue));
        packet.getUhcServerQueues().forEach(queue -> queueHandler.getQueueMap().put(queue.getId(), queue));
    }
}
