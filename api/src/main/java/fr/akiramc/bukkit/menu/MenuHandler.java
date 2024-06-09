package fr.akiramc.bukkit.menu;

import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

/**
 * Handles menu, to open, close and get menus
 *
 * @see BukkitAPI#getMenuHandler()
 */
public interface MenuHandler {
    /**
     * Opens a menu for a player
     *
     * @param player The {@link Player}
     * @param menu   The {@link Menu}
     */
    void openMenu(Player player, Menu menu);

    /**
     * Closes a menu for a player
     *
     * @param player The {@link Player}
     * @return The {@link Menu} the player has opened
     */
    Menu getByPlayer(UUID player);

    /**
     * Closes a menu for a player
     *
     * @return A map of all opened menus
     */
    Map<UUID, Menu> getOpenedMenus();
}
