package fr.rhodless.bukkit.command.impl;


import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.menu.impl.ProfileMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class ProfileCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"profil", "profile"})
    public void seeProfile(Player sender) {
        bukkitEngine.getMenuHandler().openMenu(sender, new ProfileMenu());
    }
}
