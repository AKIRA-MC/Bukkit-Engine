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
public class KeyValueSidebarEntry extends SidebarEntry {

    private String key;
    private String value;

    /**
     * Creates a new key/value sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     */
    public KeyValueSidebarEntry(Sidebar sidebar) {
        super(sidebar);
    }

    /**
     * Creates a new key/value sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     * @param key     the key
     */
    public KeyValueSidebarEntry(Sidebar sidebar, String key) {
        this(sidebar, key, "Loading...");
    }

    /**
     * Creates a new key/value sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     * @param key     the key
     * @param value   the value
     */
    public KeyValueSidebarEntry(Sidebar sidebar, String key, Object value) {
        super(sidebar);
        this.key = key;
        this.value = ((value == null) ? null : value.toString());
    }

    /**
     * Gets the key of this sidebar entry.
     *
     * @return the key
     */
    public String getKey() {
        return key;
    }

    /**
     * Gets the key of this sidebar entry for a specified player.
     * <p>
     * This method should be overridden and return an appropriate
     * value if you want to set a different key for each player.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param player the player
     * @return the key for the specified player
     */
    public String getKeyFor(Player player) {
        return getKey();
    }

    /**
     * Defines the key of the current sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param key the key
     */
    public void setKey(String key) {
        this.key = key;
        getSidebar().update(this);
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

        return value == null ? null : ChatColor.DARK_GRAY + "▏ " + ChatColor.GRAY + getKeyFor(player) + " : " + value;
    }
}
