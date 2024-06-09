package fr.akiramc.bukkit.scoreboard;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.World;

/**
 * This handler is used to manage the scoreboards for words and players.
 */
public interface ScoreboardHandler {
    /**
     * Gets the sidebar for a world.
     *
     * @param world the world
     * @return the sidebar
     */
    Sidebar getSidebar(World world);

    /**
     * Sets the sidebar from a world to another by mirroring it.
     *
     * @param from the world to copy the sidebar from
     * @param to   the world to copy the sidebar to
     */
    void setSidebarMirror(World from, World to);

    /**
     * Removes the sidebar from a world.
     *
     * @param world               the world
     * @param updatePlayerDisplay if the player display should be updated
     */
    void removeSidebar(World world, boolean updatePlayerDisplay);
}
