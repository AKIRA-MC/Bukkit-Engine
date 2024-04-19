package fr.akiramc.bukkit.server.listener;

import com.mojang.authlib.GameProfile;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.particle.ReflectionUtils;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.disguise.BukkitDisguisePacket;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class BukkitDisguiseListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @SneakyThrows
    @IncomingPacketHandler
    public void onReceive(BukkitDisguisePacket packet) {
        UUID uniqueId = packet.getUniqueId();
        String name = packet.getName();

        Player player = bukkitEngine.getServer().getPlayer(uniqueId);
        if (player == null) {
            return;
        }

        GameProfile gameProfile = ((CraftPlayer) player).getHandle().getProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", name);
    }
}
