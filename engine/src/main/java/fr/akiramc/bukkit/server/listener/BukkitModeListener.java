package fr.akiramc.bukkit.server.listener;

import fr.akiramc.shared.mode.ClientModeHandler;
import fr.akiramc.shared.mode.protocol.DefaultModeListener;
import fr.akiramc.shared.mode.protocol.ModeRemovePacket;
import fr.akiramc.shared.mode.protocol.ModeUpdatePacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;

public class BukkitModeListener extends DefaultModeListener {
    public BukkitModeListener(ClientModeHandler modeHandler) {
        super(modeHandler);
    }

    @IncomingPacketHandler
    @Override
    public void onRemove(ModeRemovePacket packet) {
        super.onRemove(packet);
    }

    @IncomingPacketHandler
    @Override
    public void onUpdate(ModeUpdatePacket packet) {
        super.onUpdate(packet);
    }
}
