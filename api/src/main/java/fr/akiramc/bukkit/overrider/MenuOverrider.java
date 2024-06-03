package fr.akiramc.bukkit.overrider;

import fr.akiramc.bukkit.menu.Menu;

public interface MenuOverrider {
    Class<? extends Menu> getSettingsMenu();

    Class<? extends Menu> getMatchHistoryMenu();

    Class<? extends Menu> getStatisticsMenu();
}
