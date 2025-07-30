package fr.akiramc.bukkit.scoreboard.sidebar.entries;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * This is the key/value sidebar entry.
 */
public class LegacyKeyValueSidebarEntry extends SidebarEntry {
    private String key;
    private String value;

    /**
     * Creates a new key/value sidebar entry.
     * <p>
     * The size of the combined key and value must be 33 characters or less.
     *
     * @param sidebar the sidebar
     */
    public LegacyKeyValueSidebarEntry(Sidebar sidebar) {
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
    public LegacyKeyValueSidebarEntry(Sidebar sidebar, String key) {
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
    public LegacyKeyValueSidebarEntry(Sidebar sidebar, String key, Object value) {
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
     * Gets the value of this sidebar entry.
     *
     * @return the value
     */
    public String getValue() {
        return value;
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
        String value = getValueFor(player);
        if (value == null) {
            return null;
        }

        String lastColor = "§7";
        for (int i = 0; i < value.length(); i++) {
            char c = value.toCharArray()[i];
            if (c == '\u00A7') {
                lastColor = "\u00A7" + value.toCharArray()[i + 1];
            }
        }
        if (lastColor.equals("§7")) {
            lastColor = "§6";
        }

        return lastColor + " ┃ " + ChatColor.WHITE + getKeyFor(player) + ": " + value;
    }
}
