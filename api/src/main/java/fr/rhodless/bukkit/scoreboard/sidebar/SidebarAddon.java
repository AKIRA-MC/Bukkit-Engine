package fr.rhodless.bukkit.scoreboard.sidebar;

import com.google.common.base.Preconditions;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
