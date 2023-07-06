package fr.rhodless.bukkit.player;

import org.bukkit.entity.Player;

public interface PlayerHandler {
    BukkitPlayer getPlayer(Player player);

    void unregisterPlayer(Player player);
}
