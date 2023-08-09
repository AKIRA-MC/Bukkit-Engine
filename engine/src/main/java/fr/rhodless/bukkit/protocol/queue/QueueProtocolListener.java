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
        queueHandler.getQueues().clear();
        queueHandler.getQueues().addAll(packet.getGameServerQueues());
        queueHandler.getQueues().addAll(packet.getUhcServerQueues());
    }

}
