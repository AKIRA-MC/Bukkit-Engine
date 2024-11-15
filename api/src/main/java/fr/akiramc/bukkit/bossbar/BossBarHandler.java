package fr.akiramc.bukkit.bossbar;

import java.awt.*;
import java.util.Set;

/**
 * Handles boss bars to create and manage them.
 */
public interface BossBarHandler {
    /**
     * Creates a boss bar with the given message, progress, color and style.
     *
     * @param message  The message to display
     * @param progress The progress of the boss bar
     * @param color The color of the boss bar
     * @param barStyle The style of the boss bar
     * @return The created boss bar
     */
    BossBar createBossBar(String message, float progress, Color color, BarStyle barStyle);

    /**
     * Returns the list of all active boss bars.
     *
     * @return The boss bars
     */
    Set<BossBar> getBossBars();
}
