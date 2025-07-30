package fr.akiramc.bukkit.scoreboard.sidebar;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.scoreboard.EnginePlayerScoreboard;
import fr.akiramc.bukkit.scoreboard.EngineScoreboardHandler;
import fr.akiramc.bukkit.scoreboard.sidebar.addons.SeparatorSidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.shared.API;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.libs.jline.internal.Preconditions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.logging.Level;

public class EngineSidebar implements Sidebar {
    private final BukkitEngine bukkitEngine;

    public static final int MAX_ENTRIES = 200;
    public static final int MAX_DISPLAYED_ENTRIES = 15;

    public static String SIDEBAR_START_LINE = SeparatorSidebarAddon.SeparatorEntry.getInvisibleLine(0);
    public static String SIDEBAR_END_LINE = SeparatorSidebarAddon.SeparatorEntry.getInvisibleLine(MAX_DISPLAYED_ENTRIES - 1);
    public static String SIDEBAR_LINE_LEGACY = "§7§m------------------";

    private final EngineScoreboardHandler scoreboardManager;

    private final EnumMap<SidebarPriority, List<SidebarAddon>> addonsSlots = new EnumMap<>(SidebarPriority.class);

    private final List<SidebarEntry> entries = new ArrayList<>();
    private final Set<UUID> playersDisplayUpdate = new HashSet<>();

    private String title = "§6§lAKIRA";

    private boolean domainDisplay = true;

    private boolean addonsUpdated;
    private boolean displayUpdate;

    public EngineSidebar(BukkitEngine bukkitEngine, EngineScoreboardHandler scoreboardManager) {
        this.bukkitEngine = bukkitEngine;
        this.scoreboardManager = scoreboardManager;
        for (SidebarPriority priority : SidebarPriority.values()) {
            addonsSlots.put(priority, new ArrayList<>());
        }
    }

    @Override
    public EngineScoreboardHandler getScoreboardHandler() {
        return scoreboardManager;
    }

    @Override
    public Iterator<SidebarAddon> getRegisteredAddons() {
        Iterator<List<SidebarAddon>> addonsListIt = addonsSlots.values().iterator();

        return new Iterator<>() {
            private Iterator<SidebarAddon> addonsIt;

            {
                gotoNext(true);
            }

            @Override
            public boolean hasNext() {
                return addonsIt != null && addonsIt.hasNext();
            }

            @Override
            public SidebarAddon next() {
                if (addonsIt == null) {
                    throw new NoSuchElementException();
                }
                try {
                    return addonsIt.next();
                } finally {
                    gotoNext(false);
                }
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            private void gotoNext(boolean firstTime) {
                while (firstTime || (addonsIt != null && !addonsIt.hasNext())) {
                    firstTime = false;
                    if (addonsListIt.hasNext()) {
                        addonsIt = addonsListIt.next().iterator();
                    } else {
                        addonsIt = null;
                    }
                }
            }
        };
    }

    @Override
    public void registerAddon(SidebarAddon addon) {
        registerAddon(addon, SidebarPriority.NORMAL);
    }

    @Override
    public void registerAddon(SidebarAddon addon, SidebarPriority priority) {
        Preconditions.checkNotNull(addon);
        Preconditions.checkNotNull(priority);

        if (addonsSlots.get(priority).contains(addon)) {
            throw new IllegalStateException("This addon is already registered to priority " + priority);
        }

        addonsSlots.get(priority).add(addon);
        addonsUpdated = true;
    }

    @Override
    public void unregisterAddon(SidebarAddon addon) {
        for (SidebarPriority priority : SidebarPriority.values()) {
            unregisterAddon(addon, priority);
        }
    }

    @Override
    public void unregisterAddon(SidebarAddon addon, SidebarPriority priority) {
        if (addonsSlots.get(priority).remove(addon)) {
            addonsUpdated = true;
        }
    }

    @Override
    public void unregisterAddon(JavaPlugin plugin) {
        for (SidebarPriority priority : SidebarPriority.values()) {
            unregisterAddon(plugin, priority);
        }
    }

    @Override
    public void unregisterAddon(JavaPlugin plugin, SidebarPriority priority) {
        Iterator<SidebarAddon> it = addonsSlots.get(priority).iterator();

        while (it.hasNext()) {
            if (it.next().getPlugin().equals(plugin)) {
                it.remove();
                addonsUpdated = true;
            }
        }
    }

    @Override
    public void update() {
        displayUpdate = true;
        playersDisplayUpdate.clear();
    }

    @Override
    public void update(Player player) {
        if (!displayUpdate) {
            playersDisplayUpdate.add(player.getUniqueId());
        }
    }

    @Override
    public void update(SidebarEntry entry) {
        update();
    }

    @Override
    public void update(Player player, SidebarEntry entry) {
        update(player);
    }

    public void tick(Set<UUID> worlds, int ticks) {
        if (ticks % 10 == 0) {
            updateEntries();

            if (!displayUpdate) {
                Iterator<UUID> it = playersDisplayUpdate.iterator();

                while (it.hasNext()) {
                    UUID playerUniqueId = it.next();
                    it.remove();

                    Player player = Bukkit.getPlayer(playerUniqueId);
                    if (player != null) {
                        updateSidebarFor(player);
                    }
                }
            }
        }

        if (ticks % 2 == 0) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (worlds.contains(player.getWorld().getUID())) {
                    if (displayUpdate) {
                        updateSidebarFor(player);
                    }

                    if (domainDisplay) {
                        updateDomainDisplayFor(player);
                    }
                }
            }

            if (displayUpdate) {
                displayUpdate = false;
            }
        }
    }

    public void remove(UUID world, boolean updatePlayerDisplay) {
        if (!updatePlayerDisplay) {
            tick(Collections.singleton(world), 0);
        }

        addonsSlots.clear();
        entries.clear();
        playersDisplayUpdate.clear();

        if (updatePlayerDisplay) {
            throw new UnsupportedOperationException("updatePlayerDisplay isn't supported yet!");
        }
    }

    private void updateSidebarFor(Player player) {
        EnginePlayerScoreboard playerScoreboard = bukkitEngine.getPlayerHandler().getPlayer(player).getPlayerScoreboard();

        if (playerScoreboard == null) {
            return;
        }

        boolean legacy = BukkitAPI.isLegacyVersion(player);
        List<String> lines = new ArrayList<>();
        lines.add(legacy ? SIDEBAR_LINE_LEGACY : SIDEBAR_START_LINE);

        int position = 1;
        int maxPosition = MAX_DISPLAYED_ENTRIES - (domainDisplay ? 2 : 0);

        for (SidebarEntry entry : entries) {
            String line = entry.getLine(player, Collections.unmodifiableList(lines), position, maxPosition - position);

            if (line != null) {
                lines.add(line);
                if (++position >= maxPosition) {
                    break;
                }
            }
        }

        if (domainDisplay) {
            lines.addAll(getDomainDisplay(legacy));
        }

        playerScoreboard.updateSidebar(player, title, lines);
    }

    private void updateDomainDisplayFor(Player player) {
        EnginePlayerScoreboard playerScoreboard = bukkitEngine.getPlayerHandler().getPlayer(player).getPlayerScoreboard();

        if (playerScoreboard == null) {
            return;
        }

        String[] currentLines = playerScoreboard.getOldLines();

        int index = 0;
        for (int i = currentLines.length - 1; i > 0; i--) {
            if (currentLines[i] != null) {
                index = i;
                break;
            }
        }

        if (index < 2) {
            return;
        }

        boolean legacy = BukkitAPI.isLegacyVersion(player);
        playerScoreboard.updateLines(player, index - 1, getDomainDisplay(legacy));
    }

    private List<String> getDomainDisplay(boolean legacy) {
        if (legacy) {
            return Arrays.asList(" " + getScoreboardHandler().getDomainDisplay(), SIDEBAR_LINE_LEGACY);
        } else {
            return Arrays.asList(SIDEBAR_END_LINE, getScoreboardHandler().getDomainDisplay());
        }
    }

    @Override
    public void setDomainDisplay(boolean domainDisplay) {
        this.domainDisplay = domainDisplay;
    }

    @Override
    public void updateEntries() {
        if (!addonsUpdated) {
            return;
        }

        addonsUpdated = false;

        update();
        entries.clear();

        for (SidebarPriority priority : SidebarPriority.values()) {
            for (SidebarAddon addon : addonsSlots.get(priority)) {
                try {
                    Iterable<? extends SidebarEntry> newEntries = addon.registerEntries(this, entries);

                    if (newEntries == null) {
                        continue;
                    }

                    for (SidebarEntry entry : newEntries) {
                        if (entries.size() >= MAX_ENTRIES) {
                            break;
                        }

                        entries.add(entry);
                    }
                } catch (Exception e) {
                    API.getLogger().log(Level.WARNING,
                            "Error while registering entries with addon \"" + addon + "\"", e);
                }
            }
        }
    }

    @Override
    public void updateTitle(String title) {
        this.title = title;
    }
}
