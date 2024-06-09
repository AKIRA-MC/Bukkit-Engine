package fr.akiramc.bukkit.scoreboard.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;

/**
 * This is the separator sidebar addon.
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

    /**
     * Registers the entries.
     *
     * @param sidebar        the sidebar
     * @param currentEntries the current entries
     * @return the entries
     */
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

    /**
     * This is the separator sidebar entry.
     */
    public static class SeparatorEntry extends SidebarEntry {
        private static final ChatColor[] INVISIBLE_CHARS = ChatColor.values();

        /**
         * Creates a new separator sidebar entry.
         *
         * @param sidebar the sidebar
         */
        public SeparatorEntry(Sidebar sidebar) {
            super(sidebar);
        }

        /**
         * Returns the invisible line.
         *
         * @param position the position
         * @return the invisible line
         */
        public static String getInvisibleLine(int position) {
            return INVISIBLE_CHARS[position / INVISIBLE_CHARS.length % INVISIBLE_CHARS.length].toString()
                    + INVISIBLE_CHARS[position % INVISIBLE_CHARS.length];
        }

        /**
         * Returns the invisible line.
         *
         * @param player        the player
         * @param slots         the current lines slots
         * @param position      the line position
         * @param remainingSize the remaining size on the sidebar
         * @return the line
         */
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
