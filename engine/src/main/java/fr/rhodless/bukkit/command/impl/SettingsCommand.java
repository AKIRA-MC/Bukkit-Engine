package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.menu.impl.settings.SettingsMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class SettingsCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "settings", description = "Modifier vos paramètres")
    public void seeSettings(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new SettingsMenu(null));
    }
}
