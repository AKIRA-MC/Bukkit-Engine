package fr.akiramc.bukkit.scoreboard.sidebar.entries;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * This is the simple sidebar entry.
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

    /**
     * Returns the line.
     *
     * @param player        the player
     * @param slots         the current lines slots
     * @param position      the line position
     * @param remainingSize the remaining size on the sidebar
     * @return the line
     */
    @Override
    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
        return text;
    }
}
