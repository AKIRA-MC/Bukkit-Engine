package fr.akiramc.bukkit.scoreboard.sidebar;

import com.google.common.base.Preconditions;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * This abstract class represents the sidebar addon.
 */
public abstract class SidebarAddon {
    private final JavaPlugin plugin;
    private final String name;

    /**
     * @param plugin the plugin
     * @param name   the name
     */
    public SidebarAddon(JavaPlugin plugin, String name) {
        Preconditions.checkNotNull(plugin);
        this.plugin = plugin;
        this.name = name;
    }

    /**
     * Gets the plugin.
     *
     * @return the plugin
     */
    public JavaPlugin getPlugin() {
        return plugin;
    }

    /**
     * Gets the nam of the addon.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Registers the entries.
     *
     * @param sidebar        the sidebar
     * @param currentEntries the current entries
     * @return the entries
     */
    public abstract Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries);
}
