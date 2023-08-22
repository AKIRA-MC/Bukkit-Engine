package fr.rhodless.bukkit.scoreboard.sidebar.entries;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.entity.Player;

import java.util.List;

public abstract class SidebarEntry {

    private final Sidebar sidebar;

    public SidebarEntry(Sidebar sidebar) {
        this.sidebar = sidebar;
    }

    public Sidebar getSidebar() {
        return sidebar;
    }

    /**
     * Gets a sidebar line for a player.
     *
     * @param player        the player
     * @param slots         the current lines slots
     * @param position      the line position
     * @param remainingSize the remaining size on the sidebar
     * @return the line content
     */
    public abstract String getLine(Player player, List<String> slots, int position, int remainingSize);
}
