package fr.rhodless.bukkit.scoreboard.sidebar.entries;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class RegularSidebarEntry extends SidebarEntry {

    private String value;

    /**
     * Creates a new regular sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     */
    public RegularSidebarEntry(Sidebar sidebar) {
        super(sidebar);
    }

    /**
     * Creates a regular sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     * @param value   the value
     */
    public RegularSidebarEntry(Sidebar sidebar, Object value) {
        super(sidebar);
        this.value = ((value == null) ? null : value.toString());
    }

    /**
     * Gets the value of this sidebar entry.
     *
     * @return the value
     */
    public String getValue() {
        return value;
    }

    /**
     * Gets the value of this sidebar entry for a specified player.
     * <p>
     * This method should be overridden and return an appropriate
     * value if you want to set a different value for each player.
     *
     * @param player the player
     * @return the value for the specified player
     */
    public String getValueFor(Player player) {
        return getValue();
    }

    /**
     * Defines the value of the current sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param value the value
     */
    public void setValue(Object value) {
        String newValue = (value == null) ? null : value.toString();

        if (newValue != null) {
            if (newValue.equals(this.value)) {
                return;
            }
        } else if (this.value == null) {
            return;
        }

        this.value = newValue;
        getSidebar().update(this);
    }

    @Override
    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
        String value = getValueFor(player);

        return value == null ? null : ChatColor.DARK_GRAY + "▏ " + ChatColor.GRAY + value;
    }
}
