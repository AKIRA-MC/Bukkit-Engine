package fr.rhodless.bukkit.scoreboard.sidebar.addons;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class SeparatorSidebarAddon extends SidebarAddon {

    private static int ID_INDEX;

    /**
     * Creates a new separator sidebar addon.
     *
     * @param plugin the plugin
     */
    public SeparatorSidebarAddon(JavaPlugin plugin) {
        super(plugin, "separator" + ID_INDEX++);
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> currentEntries) {
        if (currentEntries.size() == 0) {
            return null;
        }

        if (currentEntries.get(currentEntries.size() - 1) instanceof SeparatorEntry) {
            return null;
        }

        return Collections.singletonList(new SeparatorEntry(sidebar));
    }

    public static class SeparatorEntry extends SidebarEntry {

        private static final ChatColor[] invisibleChars = ChatColor.values();

        /**
         * Creates a new separator sidebar entry.
         *
         * @param sidebar the sidebar
         */
        public SeparatorEntry(Sidebar sidebar) {
            super(sidebar);
        }

        public static String getInvisibleLine(int position) {
            return invisibleChars[position / invisibleChars.length % invisibleChars.length].toString()
                    + invisibleChars[position % invisibleChars.length];
        }

        @Override
        public String getLine(Player player, List<String> slots, int position, int remainingSize) {
            if (position <= 0) {
                return null;
            }

            String prevLine = slots.get(position - 1);

            if (prevLine.length() == 4 && prevLine.equals(getInvisibleLine(position - 1))) {
                return null;
            }

            return getInvisibleLine(position);
        }
    }
}
