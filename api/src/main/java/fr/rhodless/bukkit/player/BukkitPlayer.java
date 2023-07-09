package fr.rhodless.bukkit.player;

import fr.rhodless.bukkit.scoreboard.PlayerScoreboard;

public interface BukkitPlayer {
    PlayerScoreboard getPlayerScoreboard();

    void setPlayerScoreboard(PlayerScoreboard playerScoreboard);

    void clearInventory();
}
