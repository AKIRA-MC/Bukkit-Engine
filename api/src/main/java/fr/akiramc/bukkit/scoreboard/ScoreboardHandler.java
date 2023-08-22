package fr.akiramc.bukkit.scoreboard;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.World;

public interface ScoreboardHandler {
    Sidebar getSidebar(World world);

    void setSidebarMirror(World from, World to);

    void removeSidebar(World world, boolean updatePlayerDisplay);
}
