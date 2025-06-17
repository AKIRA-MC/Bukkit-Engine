package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.player.menu.punishments.BanListMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class BanListCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "banlist")
    public void banListCommand(Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new BanListMenu(bukkitEngine));
    }
}
