package fr.rhodless.bukkit.scoreboard.sidebar;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public enum SidebarPriority {

    FIRST(0),
    TOP(1),
    NORMAL(2),
    BOTTOM(3),
    LAST(4);

    private final int slot;

    SidebarPriority(int slot) {
        this.slot = slot;
    }

    public int getSlot() {
        return slot;
    }
}
