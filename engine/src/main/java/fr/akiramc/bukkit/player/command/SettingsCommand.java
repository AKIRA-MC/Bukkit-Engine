package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.player.menu.settings.SettingsMenu;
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
