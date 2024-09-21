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
     * Get the class of the match match menu.
     *
     * @return The class of the match match menu.
     */
    Class<? extends Menu> getMatchMatchMenu();

    /**
     * Get the class of the statistics menu.
     *
     * @return The class of the statistics menu.
     */
    Class<? extends Menu> getStatisticsMenu();
}
