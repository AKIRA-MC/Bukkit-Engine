package fr.akiramc.bukkit.server.football;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Color;

@Getter
@RequiredArgsConstructor
public enum FootballTeam {
    RED("Rouge", ChatColor.RED, Color.RED),
    BLUE("Bleu", ChatColor.BLUE, Color.BLUE);

    private final String name;
    private final ChatColor chatColor;
    private final Color color;

    public String getDisplayName() {
        return chatColor + name;
    }
}
