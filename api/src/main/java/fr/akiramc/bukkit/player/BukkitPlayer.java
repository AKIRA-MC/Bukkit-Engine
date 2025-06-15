package fr.akiramc.bukkit.player;

import fr.akiramc.bukkit.scoreboard.PlayerScoreboard;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

/**
 * This interface is used to manage a specific player.
 */
public interface BukkitPlayer {
    /**
     * Get the player's scoreboard
     *
     * @return The player's scoreboard
     */
    PlayerScoreboard getPlayerScoreboard();

    /**
     * Set the player's scoreboard
     *
     * @param playerScoreboard The player's scoreboard
     */
    void setPlayerScoreboard(PlayerScoreboard playerScoreboard);

    /**
     * Clear the player's inventory
     */
    void clearInventory();

    /**
     * Get the player's name
     *
     * @return True if the player is in report cooldown
     */
    boolean isReportCooldown();

    /**
     * Set the player's report cooldown
     *
     * @param reportCooldown True if the player is in report cooldown
     */
    void setReportCooldown(boolean reportCooldown);

    /**
     * Returns the {@link Player}
     *
     * @return The player
     * @see org.bukkit.Bukkit#getPlayer(UUID)
     */
    Player getPlayer();

    /**
     * Returns the current locations of the blocks that are only displayed on the client side
     *
     * @return The current locations of the blocks that are only displayed on the client side
     */
    List<Location> getClientSideBlocks();

    double getLatestMaxClicksPerSecond();

    double getClicksPerSecond();

    double getMaxClicksPerSecond();

    Punishment getPunishment(BukkitServerType serverType, PunishmentType punishmentType);

    double getSensitivity();

    void setSensitivity(double finalSensitivity);
}
