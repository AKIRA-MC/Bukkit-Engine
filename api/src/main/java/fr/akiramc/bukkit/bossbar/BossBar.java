package fr.akiramc.bukkit.bossbar;

import org.bukkit.entity.Player;

import java.awt.*;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a boss bar.
 */
public interface BossBar {
    /**
     * Returns the title of the boss bar.
     *
     * @return The title of the boss bar.
     */
    String getText();

    /**
     * Sets the title of the boss bar.
     *
     * @param text The text to set
     * @return The boss bar
     */
    BossBar setText(String text);

    /**
     * Returns the progress of the boss bar. The progress is a value between 0 and 1.
     *
     * @return The progress of the boss bar
     */
    float getProgress();

    /**
     * Sets the progress of the boss bar. The progress is a value between 0 and 1.
     *
     * @param progress The progress to set
     * @return The boss bar
     */
    BossBar setProgress(float progress);

    /**
     * Returns the color of the boss bar.
     *
     * @return The color of the boss bar
     */
    Color getColor();

    /**
     * Sets the color of the boss bar.
     *
     * @param color The color to set
     * @return The boss bar
     */
    BossBar setColor(Color color);

    /**
     * Returns the style of the boss bar.
     *
     * @return The style of the boss bar
     */
    BarStyle getBarStyle();

    /**
     * Sets the style of the boss bar.
     *
     * @param barStyle The style to set
     * @return The boss bar
     */
    BossBar setStyle(BarStyle barStyle);

    /**
     * Returns the flags of the boss bar.
     *
     * @return The flags of the boss bar
     */
    Set<BarFlag> getBarFlags();

    /**
     * Adds a flag to the boss bar.
     *
     * @param bossFlag The flag to add
     * @return The boss bar
     */
    BossBar addFlag(BarFlag bossFlag);

    /**
     * Removes a flag from the boss bar.
     *
     * @param bossFlag The flag to remove
     * @return The boss bar
     */
    BossBar removeFlag(BarFlag bossFlag);

    /**
     * Returns whether the boss bar has a flag.
     *
     * @param player The player to add
     * @return The boss bar
     */
    BossBar addPlayer(Player player);

    /**
     * Adds players to the boss bar.
     *
     * @param players The players to add
     * @return The boss bar
     */
    BossBar addPlayers(Player... players);

    /**
     * Removes a player from the boss bar.
     *
     * @param player The player to remove
     * @return The boss bar
     */
    BossBar removePlayer(Player player);

    /**
     * Removes all players from the boss bar.
     *
     * @return The boss bar
     */
    BossBar removeAll();

    /**
     * Returns the players viewing the boss bar.
     *
     * @return The players viewing the boss bar
     */
    Set<UUID> getPlayers();

    /**
     * Shows the boss bar to all players.
     *
     * @return The boss bar
     * @see #addPlayer(Player)
     * @see #getPlayers()
     */
    BossBar show();

    /**
     * Hides the boss bar from all players.
     *
     * @return The boss bar
     */
    BossBar hide();

    /**
     * Returns whether the boss bar is visible.
     *
     * @return true if the boss bar is visible
     */
    boolean isVisible();

    /**
     * Destroys the boss bar.
     */
    void destroy();
}
