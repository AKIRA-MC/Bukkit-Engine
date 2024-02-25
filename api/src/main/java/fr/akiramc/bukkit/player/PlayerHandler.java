package fr.akiramc.bukkit.player;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface PlayerHandler {
    BukkitPlayer getPlayer(Player player);

    BukkitPlayer getPlayer(UUID uniqueId);

    void unregisterPlayer(Player player);
}
