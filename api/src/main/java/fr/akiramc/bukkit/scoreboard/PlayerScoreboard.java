package fr.akiramc.bukkit.scoreboard;

import fr.akiramc.bukkit.player.BukkitPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Collection;

/**
 * This interface represents the player scoreboard.
 */
public interface PlayerScoreboard {
    /**
     * Gets the players scoreboard.
     *
     * @return the scoreboard
     */
    Scoreboard getScoreboard();

    /**
     * This method updates the sidebar of a player.
     *
     * @param player the player
     * @param title  the title
     * @param lines  the lines
     */
    void updateSidebar(Player player, String title, Collection<String> lines);

    /**
     * This method deletes the sidebar of a player.
     *
     * @param bukkitPlayer the player
     * @param player       the player
     */
    void deleteScoreboard(BukkitPlayer bukkitPlayer, Player player);

    /**
     * This method updates the lines of a player.
     *
     * @param player the player
     * @param index  the index
     * @param lines  the lines
     */
    void updateLines(Player player, int index, Collection<String> lines);

    /**
     * This method sets the player list objective.
     *
     * @param type the type of the objective
     * @return the objective
     */
    Objective setPlayerListObjective(String type);
}
