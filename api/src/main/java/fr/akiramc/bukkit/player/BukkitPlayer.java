package fr.akiramc.bukkit.player;

import fr.akiramc.bukkit.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

public interface BukkitPlayer {
    PlayerScoreboard getPlayerScoreboard();

    void setPlayerScoreboard(PlayerScoreboard playerScoreboard);

    void clearInventory();

    boolean isReportCooldown();

    void setReportCooldown(boolean reportCooldown);

    Player getPlayer();
}
