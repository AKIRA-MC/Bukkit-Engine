package fr.akiramc.bukkit.overrider;

import fr.akiramc.bukkit.menu.Menu;

/**
 * This interface is used to override the default menus.
 */
public interface MenuOverrider {
    /**
     * Get the class of the main menu.
     *
     * @return The class of the settings menu.
     */
    Class<? extends Menu> getSettingsMenu();

    /**
     * Get the class of the match history menu.
     *
     * @return The class of the match history menu.
     */
    Class<? extends Menu> getMatchHistoryMenu();

    /**
     * Get the class of the statistics menu.
     *
     * @return The class of the statistics menu.
     */
    Class<? extends Menu> getStatisticsMenu();
}
