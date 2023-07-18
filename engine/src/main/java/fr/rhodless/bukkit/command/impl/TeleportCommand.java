package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class TeleportCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "tp", weight = RankWeight.MOD)
    public void teleport(Player sender, @Param(name = "joueur") Player target) {
        sender.sendMessage(CC.prefix("§fVous avez été téléporté à §a" + target.getName() + "§f."));

        sender.teleport(target);
    }

    @Command(names = {"tphere", "s"}, weight = RankWeight.MOD)
    public void teleportHere(Player sender, @Param(name = "joueur") Player target) {
        sender.sendMessage(CC.prefix("§fVous avez téléporté §a" + target.getName() + "§f à vous."));

        target.teleport(sender);
    }
}
