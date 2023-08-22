package fr.rhodless.bukkit.scoreboard.sidebar;

import com.google.common.base.Preconditions;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public abstract class SidebarAddon {

    private final JavaPlugin plugin;
    private final String name;

    public SidebarAddon(JavaPlugin plugin, String name) {
        Preconditions.checkNotNull(plugin);
        this.plugin = plugin;
        this.name = name;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public String getName() {
        return name;
    }

    public abstract Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries);
}
