package fr.akiramc.bukkit.overrider;

import org.bukkit.entity.Player;

/**
 * This interface is used to check if a player has the permission to override the default behavior of the plugin.
 */
public interface PrivateOverrider {
    /**
     * Check if the player has the permission to override the default behavior of the plugin.
     *
     * @param player The player to check the permission of.
     * @return True if the player has the permission to override the default behavior of the plugin.
     */
    boolean hasPermission(Player player);
}
