package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class ModerationCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "mod", weight = RankWeight.MOD)
    public void broadcastMod(Player sender, @Param(name = "message", wildcard = true) String message) {
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(CC.prefix("§9§lMOD §9" + sender.getName() + " §8» §b" + message));
        Bukkit.broadcastMessage(" ");
    }

    @Command(names = "sotfkick", weight = RankWeight.MOD)
    public void softKick(CommandSender sender, @Param(name = "joueur") Player target, @Param(name = "reason", wildcard = true) String reason) {
        target.kickPlayer("Kick : §c" + reason);
    }
}
