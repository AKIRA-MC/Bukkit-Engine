package fr.akiramc.bukkit.player;

import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * This interface is used to manage a specific player.
 */
public interface PlayerHandler {
    /**
     * Get the BukkitPlayer of a {@link Player}
     *
     * @param player The player to get the BukkitPlayer of
     * @return The BukkitPlayer of the player
     */
    BukkitPlayer getPlayer(Player player);

    /**
     * Get the BukkitPlayer of a player with a unique id
     *
     * @param uniqueId The unique id of the player
     * @return The BukkitPlayer of the player
     */
    BukkitPlayer getPlayer(UUID uniqueId);

    /**
     * Unregister a player
     *
     * @param player The player to unregister
     */
    void unregisterPlayer(Player player);

    void addExperience(UUID uniqueId, int amount, String... reasons);
}
