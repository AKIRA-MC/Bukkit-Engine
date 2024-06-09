package fr.akiramc.bukkit.tablist;

import org.bukkit.entity.Player;

/**
 * This is the tab list addon.
 */
public interface TabListAddon {
    /**
     * This method is used to add a footer to the tab list.
     *
     * @param player the player
     * @return the header
     */
    String getFooter(Player player);
}
