package fr.rhodless.bukkit.scoreboard.sidebar;

import fr.rhodless.bukkit.scoreboard.ScoreboardHandler;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface Sidebar {

    /**
     * Sidebar width (characters size).
     */
    int WIDTH = 114;

    ScoreboardHandler getScoreboardManager();

    Iterator<SidebarAddon> getRegisteredAddons();

    void registerAddon(SidebarAddon addon);

    void registerAddon(SidebarAddon addon, SidebarPriority priority);

    void unregisterAddon(SidebarAddon addon);

    void unregisterAddon(SidebarAddon addon, SidebarPriority priority);

    void unregisterAddon(JavaPlugin plugin);

    void unregisterAddon(JavaPlugin plugin, SidebarPriority priority);

    void setDomainDisplay(boolean value);

    void update();

    void update(Player player);

    void update(SidebarEntry entry);

    void update(Player player, SidebarEntry entry);

    void updateTitle(String title);

    void updateEntries();
}
