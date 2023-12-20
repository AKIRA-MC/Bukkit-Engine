package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class GameModeCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"gamemode", "gm"}, weight = RankWeight.MOD_TEST)
    public void changeGameMode(Player sender,
                               @Param(name = "gamemode") GameMode gameMode,
                               @Param(name = "player", baseValue = "self") Player target) {
        target.setGameMode(gameMode);
        if (!target.equals(sender)) {
            target.sendMessage(CC.prefix("§fVous êtes désormais en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
            sender.sendMessage(CC.prefix("§fVous avez mis §a" + target.getName() + "§f en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
        } else {
            sender.sendMessage(CC.prefix("§fVous avez mis §a" + target.getName() + "§f en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
        }

    }

    private String getNiceGameModeName(GameMode gameMode) {
        return switch (gameMode) {
            case CREATIVE -> "Créatif";
            case SURVIVAL -> "Survie";
            case ADVENTURE -> "Aventure";
            case SPECTATOR -> "Spectateur";
        };
    }
}
