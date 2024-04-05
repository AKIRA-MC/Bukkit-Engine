package fr.akiramc.bukkit.overrider;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.history.HistoryMenu;
import fr.akiramc.bukkit.player.menu.settings.SettingsMenu;
import fr.akiramc.bukkit.player.menu.statistics.StatisticsMenu;
import lombok.SneakyThrows;

public class BukkitMenuOverrider implements MenuOverrider {
    private final BukkitEngine bukkitEngine;

    public BukkitMenuOverrider(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    @Override
    @SneakyThrows
    public Class<? extends Menu> getSettingsMenu() {
        return SettingsMenu.class;
    }

    @Override
    public Class<? extends Menu> getMatchHistoryMenu() {
        return HistoryMenu.class;
    }

    @Override
    public Class<? extends Menu> getStatisticsMenu() {
        return StatisticsMenu.class;
    }
}
