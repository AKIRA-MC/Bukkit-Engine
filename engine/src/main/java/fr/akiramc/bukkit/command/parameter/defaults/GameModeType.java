package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class GameModeType implements PType<GameMode> {
    @Override
    public GameMode transform(CommandSender sender, String string) {
        GameMode toReturn = null;

        switch (string.toLowerCase()) {
            case "0", "s", "survival" -> toReturn = GameMode.SURVIVAL;
            case "1", "c", "creative" -> toReturn = GameMode.CREATIVE;
            case "2", "a", "adventure" -> toReturn = GameMode.ADVENTURE;
            case "3", "sp", "spectator" -> toReturn = GameMode.SPECTATOR;
        }

        if (toReturn == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_gamemode", string));
            }
            return null;
        }

        return toReturn;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> possible = List.of("0", "s", "survival", "1", "c", "creative", "2", "a", "adventure", "3", "sp", "spectator");
        List<String> toReturn = new ArrayList<>();

        for (String s : possible) {
            if (s.toLowerCase().startsWith(string.toLowerCase())) {
                toReturn.add(s);
            }
        }

        return toReturn;
    }
}
