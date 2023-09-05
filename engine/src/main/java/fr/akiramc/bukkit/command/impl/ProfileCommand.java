package fr.akiramc.bukkit.command.impl;


import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.impl.ProfileMenu;
import fr.akiramc.bukkit.menu.impl.statistics.StatisticsMenu;
import fr.akiramc.shared.API;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"profil", "profile"})
    public void seeProfile(Player sender) {
        bukkitEngine.getMenuHandler().openMenu(sender, new ProfileMenu());
    }
    @Command(names = {"stats"}, async = true)
    public void seeStats(Player sender, @Param(name = "joueur", shouldTabCompletePlayers = true, baseValue = "self") String searchName) {
        UUID target;
        String playerName;
        if (!searchName.equalsIgnoreCase("self")) {
            target = API.getProfileHandler().getUniqueId(searchName);

            if (target == null) {
                sender.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }

            playerName = API.getProfileHandler().getUsername(target);
        } else {
            target = sender.getUniqueId();
            playerName = sender.getName();
        }

        if (target == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
            API.getStatisticsHandler().loadModel(target, statisticModel -> {
                if (statisticModel == null) {
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(sender, new StatisticsMenu(playerName, null, statisticModel));
            });
        });
    }
}
