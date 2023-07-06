package fr.rhodless.bukkit.scoreboard;

import fr.rhodless.bukkit.player.BukkitPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Collection;

public interface PlayerScoreboard {
    Scoreboard getScoreboard();

    void updateSidebar(Player player, String title, Collection<String> lines);

    void deleteScoreboard(BukkitPlayer bukkitPlayer, Player player);

    void updateLines(Player player, int index, Collection<String> lines);

    Objective setPlayerListObjective(String type);
}
