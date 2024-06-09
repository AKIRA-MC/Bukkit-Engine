package fr.akiramc.bukkit.scoreboard.sidebar;

/**
 * This enum represents the sidebar priority.
 */
public enum SidebarPriority {
    /**
     * The first priority.
     */
    FIRST(0),
    /**
     * The top priority.
     */
    TOP(1),
    /**
     * The normal priority.
     */
    NORMAL(2),
    /**
     * The bottom priority.
     */
    BOTTOM(3),
    /**
     * The last priority.
     */
    LAST(4);

    private final int slot;

    /**
     * @param slot the slot
     */
    SidebarPriority(int slot) {
        this.slot = slot;
    }

    /**
     * Gets the slot of the priority.
     *
     * @return the slot
     */
    public int getSlot() {
        return slot;
    }
}
