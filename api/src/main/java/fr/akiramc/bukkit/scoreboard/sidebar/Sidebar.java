package fr.akiramc.bukkit.scoreboard.sidebar;

import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;

/**
 * This interface represents the sidebar.
 */
public interface Sidebar {
    /**
     * The width of the sidebar.
     */
    int WIDTH = 114;

    /**
     * Gets the scoreboard handler.
     *
     * @return the scoreboard handler
     */
    ScoreboardHandler getScoreboardHandler();

    /**
     * Gets the registered addons.
     *
     * @return the registered addons
     */
    Iterator<SidebarAddon> getRegisteredAddons();

    /**
     * Registers an addon.
     *
     * @param addon the addon
     */
    void registerAddon(SidebarAddon addon);

    /**
     * Registers an addon with a priority.
     *
     * @param addon    the addon
     * @param priority the priority
     */
    void registerAddon(SidebarAddon addon, SidebarPriority priority);

    /**
     * Unregisters an addon.
     *
     * @param addon the addon to unregister
     */
    void unregisterAddon(SidebarAddon addon);

    /**
     * Unregisters an addon with a priority.
     *
     * @param addon    the addon
     * @param priority the priority
     */
    void unregisterAddon(SidebarAddon addon, SidebarPriority priority);

    /**
     * Unregisters an addon from a plugin.
     *
     * @param plugin the plugin
     */
    void unregisterAddon(JavaPlugin plugin);

    /**
     * Unregisters an addon from a plugin with a priority.
     *
     * @param plugin   the plugin
     * @param priority the priority
     */
    void unregisterAddon(JavaPlugin plugin, SidebarPriority priority);

    /**
     * Sets the domain display.
     *
     * @param value the value
     */
    void setDomainDisplay(boolean value);

    /**
     * Updates the sidebar.
     */
    void update();

    /**
     * Updates the sidebar for a player.
     *
     * @param player the player
     */
    void update(Player player);

    /**
     * Updates the sidebar with a specific entry.
     *
     * @param entry the entry
     */
    void update(SidebarEntry entry);

    /**
     * Updates the sidebar with a specific entry for a player.
     *
     * @param player the player
     * @param entry  the entry
     */
    void update(Player player, SidebarEntry entry);

    /**
     * Updates the title.
     *
     * @param title the title
     */
    void updateTitle(String title);

    /**
     * Updates the entries.
     */
    void updateEntries();
}
