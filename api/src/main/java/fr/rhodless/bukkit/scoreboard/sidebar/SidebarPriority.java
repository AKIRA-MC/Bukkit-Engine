package fr.rhodless.bukkit.scoreboard.sidebar;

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
