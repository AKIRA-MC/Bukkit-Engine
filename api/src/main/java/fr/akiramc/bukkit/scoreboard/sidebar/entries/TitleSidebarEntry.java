package fr.akiramc.bukkit.scoreboard.sidebar.entries;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * This is the title sidebar entry.
 */
public class TitleSidebarEntry extends SidebarEntry {
    public String title;

    public String color = ChatColor.YELLOW.toString();

    /**
     * Creates a new title sidebar entry.
     * <p>
     * Title supports up to 34 characters.
     *
     * @param sidebar the sidebar
     */
    public TitleSidebarEntry(Sidebar sidebar) {
        super(sidebar);
    }

    /**
     * Creates a new title sidebar entry.
     * <p>
     * Title supports up to 34 characters.
     *
     * @param sidebar the sidebar
     * @param title   the title
     */
    public TitleSidebarEntry(Sidebar sidebar, String title) {
        super(sidebar);
        setTitle(title);
    }

    /**
     * Creates a new title sidebar entry.
     * <p>
     * Title supports up to 34 characters.
     *
     * @param sidebar the sidebar
     * @param title   the title
     * @param color   the color
     */
    public TitleSidebarEntry(Sidebar sidebar, String title, String color) {
        super(sidebar);
        setTitle(title);
        setColor(color);
    }

    /**
     * Gets the title of this sidebar entry.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Defines the title of the current sidebar entry.
     * <p>
     * Title supports up to 34 characters.
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
        getSidebar().update(this);
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
        getSidebar().update(this);
    }

    /**
     * Gets the title of this sidebar entry for a specified player.
     * <p>
     * This method should be overridden and return an appropriate
     * value if you want to set a different title for each player.
     * <p>
     * Title supports up to 34 characters.
     *
     * @param player the player
     * @return the title for the specified player
     */
    public String getTitleFor(Player player) {
        return getTitle();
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
        return getColor() + ChatColor.BOLD + getTitleFor(player);
    }
}
