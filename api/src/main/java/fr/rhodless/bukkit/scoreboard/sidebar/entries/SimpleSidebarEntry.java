package fr.rhodless.bukkit.scoreboard.sidebar.entries;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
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
public class SimpleSidebarEntry extends SidebarEntry {

    private String text;

    /**
     * Creates a new simple sidebar entry.
     * <p>
     * Text supports up to 42 characters.
     *
     * @param sidebar the sidebar
     * @param text    the text
     */
    public SimpleSidebarEntry(Sidebar sidebar, String text) {
        super(sidebar);
        this.text = text;
    }

    /**
     * Gets the text of the current sidebar entry.
     *
     * @return the text
     */
    public String getText() {
        return text;
    }

    /**
     * Defines the text of the current sidebar entry.
     * <p>
     * Text supports up to 42 characters.
     *
     * @param text the text
     */
    public void setText(String text) {
        this.text = text;
        getSidebar().update(this);
    }

    @Override
    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
        return text;
    }
}
