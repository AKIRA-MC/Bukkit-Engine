package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class TeleportCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "tp", weight = RankWeight.MOD_TEST)
    public void teleport(Player sender, @Param(name = "joueur") Player target) {
        sender.sendMessage(CC.prefix("§fVous avez été téléporté à §a" + target.getName() + "§f."));

        sender.teleport(target);
    }

    @Command(names = "tppos", description = "Se téléporter dans un monde à une position", weight = RankWeight.ADMIN)
    public void teleportToWorld(Player player, @Param(name = "x") int x, @Param(name = "y") int y, @Param(name = "z") int z) {
        player.teleport(new Location(player.getWorld(), x, y, z));
        player.sendMessage(CC.prefix("Vous avez été téléporté dans le monde §e" + player.getWorld().getName() + "§f."));
    }

    @Command(names = {"tphere", "s"}, weight = RankWeight.MOD_TEST)
    public void teleportHere(Player sender, @Param(name = "joueur") Player target) {
        sender.sendMessage(CC.prefix("§fVous avez téléporté §a" + target.getName() + "§f à vous."));

        target.teleport(sender);
    }
}
