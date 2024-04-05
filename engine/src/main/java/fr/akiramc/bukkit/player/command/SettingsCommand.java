package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.menu.Menu;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class SettingsCommand {
    private final BukkitEngine bukkitEngine;

    @SneakyThrows
    @Command(names = "settings", description = "Modifier vos paramètres")
    public void seeSettings(Player sender) {
        Menu settingsMenu = bukkitEngine.getMenuOverrider().getSettingsMenu().getConstructor(Menu.class).newInstance((Object) null);
        BukkitAPI.getMenuHandler().openMenu(sender, settingsMenu);
    }
}
