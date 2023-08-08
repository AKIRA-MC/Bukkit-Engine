package fr.rhodless.bukkit.command.impl;


import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.menu.impl.ProfileMenu;
import fr.rhodless.bukkit.menu.impl.statistics.StatisticsMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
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
                BukkitAPI.getMenuHandler().openMenu(sender, new StatisticsMenu(playerName, null, statisticModel));
            });
        });
    }
}
