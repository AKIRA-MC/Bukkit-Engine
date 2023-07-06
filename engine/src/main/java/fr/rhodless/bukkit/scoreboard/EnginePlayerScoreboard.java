package fr.rhodless.bukkit.scoreboard;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.player.BukkitPlayer;
import fr.rhodless.bukkit.scoreboard.sidebar.EngineObjective;
import fr.rhodless.bukkit.scoreboard.sidebar.EngineSidebar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EnginePlayerScoreboard implements PlayerScoreboard {
    private Scoreboard scoreboard;

    private EngineObjective sidebar;

    private String localTitle = "";

    private int sidebarHash;

    private final String[] oldLines = new String[EngineSidebar.MAX_DISPLAYED_ENTRIES];

    private Objective playerListObjective;
    private Objective playerHeadObjective;

    public EnginePlayerScoreboard(Player player) {
        // Create new Bukkit scoreboard
        Bukkit.getScheduler().runTask(BukkitEngine.getInstance(), () -> {
            scoreboard = Bukkit.getServer().getScoreboardManager().getNewScoreboard();
            player.setScoreboard(scoreboard);
        });
    }

    @Override
    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public void updateSidebar(Player player, String title, Collection<String> lines) {
        int hash = lines.hashCode() + title.hashCode();

        if (sidebarHash == hash) {
            return;
        }

        sidebarHash = hash;

        if (sidebar == null) {
            sidebar = new EngineObjective(player, title);

            sidebar.init();
            sidebar.display();

            localTitle = title;
        }

        if (!localTitle.equals(title)) {
            sidebar.updateTitle(title);
            localTitle = title;
        }

        String[] newLines = lines.toArray(new String[EngineSidebar.MAX_DISPLAYED_ENTRIES]);

        for (int line = 0; line < EngineSidebar.MAX_DISPLAYED_ENTRIES; line++) {
            String oldLine = oldLines[line];
            String newLine = newLines[line];

            oldLines[line] = newLine;

            if (oldLine != null && newLine == null) {
                sidebar.removeLine(line);
                continue;
            }

            if (newLine != null && !newLine.equals(oldLine)) {
                sidebar.setLine(line, newLine);
            }
        }
    }

    public void deleteScoreboard(BukkitPlayer bukkitPlayer, Player player) {
        player.setScoreboard(Bukkit.getServer().getScoreboardManager().getMainScoreboard());
        bukkitPlayer.setPlayerScoreboard(null);
        scoreboard = null;
        sidebar = null;
    }

    public void updateLines(Player player, int index, Collection<String> lines) {
        if (index < 1) {
            return;
        }
        List<String> currentLines = new ArrayList<>(Arrays.asList(Arrays.copyOfRange(oldLines, 0, index)));
        currentLines.addAll(lines);
        updateSidebar(player, localTitle, currentLines);
    }

    public String[] getOldLines() {
        return oldLines;
    }

    public Objective setPlayerListObjective(String type) {
        if (type == null) {
            if (playerListObjective != null) {
                playerListObjective.unregister();
            }
            return null;
        }

        if (playerListObjective != null) {
            if (playerListObjective.getCriteria().equals(type)) {
                return playerListObjective;
            }
            playerListObjective.unregister();
        }

        playerListObjective = getScoreboard().registerNewObjective("_pPL", type);
        playerListObjective.setDisplaySlot(DisplaySlot.PLAYER_LIST);

        return playerListObjective;
    }

    public Objective setPlayerHeadObjective(String type) {
        if (type == null) {
            if (playerHeadObjective != null) {
                playerHeadObjective.unregister();
            }
            return null;
        }

        if (playerHeadObjective != null) {
            if (playerHeadObjective.getCriteria().equals(type)) {
                return playerHeadObjective;
            }
            playerHeadObjective.unregister();
        }

        playerHeadObjective = getScoreboard().registerNewObjective("_pBN", type);
        playerHeadObjective.setDisplaySlot(DisplaySlot.BELOW_NAME);

        return playerHeadObjective;
    }

    public Objective getPlayerListObjective() {
        return playerListObjective;
    }

    public Objective getPlayerHeadObjective() {
        return playerHeadObjective;
    }
}
