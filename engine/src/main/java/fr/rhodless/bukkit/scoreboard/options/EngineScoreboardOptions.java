package fr.rhodless.bukkit.scoreboard.options;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.scoreboard.EngineScoreboardHandler;
import fr.rhodless.bukkit.scoreboard.EnginePlayerScoreboard;
import fr.rhodless.bukkit.scoreboard.PlayerScoreboard;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;

import java.util.*;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineScoreboardOptions implements ScoreboardOptions {

    private final EngineScoreboardHandler scoreboardManager;

    private boolean showTabKills;

    private boolean showTabHealth;

    private final Map<UUID, Integer> killScores = new HashMap<>(); // ToDo: reset scores or make a better solution

    public EngineScoreboardOptions(EngineScoreboardHandler scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    private Set<UUID> getWorlds() {
        Set<UUID> worlds = new HashSet<>(1);
        for (Map.Entry<UUID, EngineScoreboardOptions> optionsEntry : scoreboardManager.optionsByWorld.entrySet()) {
            if (optionsEntry.getValue() == this) {
                worlds.add(optionsEntry.getKey());
            }
        }
        return worlds;
    }

    @Override
    public boolean isShowTabKills() {
        return showTabKills;
    }

    @Override
    public void setShowTabKills(boolean showTabKills) {
        if (this.showTabKills == showTabKills) {
            return;
        }
        this.showTabKills = showTabKills;

        Set<UUID> worlds = getWorlds();

        //synchronized (scoreboardManager.getBukkitEngine().getPlayerManager().getTiPlayersSyncLock()) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (worlds.contains(player.getWorld().getUID())) {
                updateShowTabKillsFor(player);
            }
        }

        if (showTabKills) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                onPlayerKillsUpdate(player, null, false);
            }
        }
        //}
    }

    @Override
    public boolean isShowTabHealth() {
        return showTabHealth;
    }

    @Override
    public void setShowTabHealth(boolean showTabHealth) {
        if (this.showTabHealth == showTabHealth) {
            return;
        }
        this.showTabHealth = showTabHealth;

        Set<UUID> worlds = getWorlds();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (worlds.contains(player.getWorld().getUID())) {
                updateShowTabHealthFor(player);
            }
        }
    }

    public void update(Player player) {
        updateShowTabKillsFor(player);
        updateShowTabHealthFor(player);
    }

    private void updateShowTabKillsFor(Player player) {
        if (!showTabKills && showTabHealth) {
            return;
        }

        PlayerScoreboard playerScoreboard = BukkitAPI.getPlayerHandler().getPlayer(player).getPlayerScoreboard();

        if (playerScoreboard == null) {
            return;
        }

        Objective objective = playerScoreboard.setPlayerListObjective(showTabKills ? "dummy" : null);

        if (objective == null) {
            return;
        }

        //synchronized (scoreboardManager.getBukkitEngine().getPlayerManager().getTiPlayersSyncLock()) {
        for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
            int currentKills = killScores.getOrDefault(otherPlayer.getUniqueId(), 0);

            objective.getScore(otherPlayer.getName()).setScore(currentKills);
        }
        //}
    }

    private void updateShowTabHealthFor(Player player) {
        if (!showTabHealth && showTabKills) {
            return;
        }

        PlayerScoreboard playerScoreboard = BukkitAPI.getPlayerHandler().getPlayer(player).getPlayerScoreboard();

        if (playerScoreboard == null) {
            return;
        }

        Objective objective = playerScoreboard.setPlayerListObjective(showTabHealth ? "health" : null);

        if (objective == null) {
            return;
        }

        for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
            objective.getScore(otherPlayer.getName()).setScore((int) otherPlayer.getHealth());
        }
    }

    public void onPlayerKillsUpdate(Player player, Player forPlayer, boolean addKill) {
        if (!showTabKills) {
            return;
        }


        int kills = killScores.getOrDefault(player.getUniqueId(), 0);
        if (addKill) {
            kills += 1;
            killScores.put(player.getUniqueId(), kills);
        }

        if (forPlayer == null) {
            for (Player otherPlayer : player.getWorld().getPlayers()) {
                EnginePlayerScoreboard otherPlayerScoreboard = BukkitEngine.getInstance().getPlayerHandler().getPlayer(otherPlayer).getPlayerScoreboard();

                if (otherPlayerScoreboard != null) {
                    return;
                }

                Objective otherObjective = otherPlayerScoreboard.getPlayerListObjective();

                if (otherObjective != null) {
                    otherObjective.getScore(player.getName()).setScore(kills);
                }
            }
        } else {
            EnginePlayerScoreboard forPlayerScoreboard = BukkitEngine.getInstance().getPlayerHandler().getPlayer(forPlayer).getPlayerScoreboard();

            if (forPlayerScoreboard == null) {
                return;
            }

            Objective forPlayerObjective = forPlayerScoreboard.getPlayerListObjective();

            if (forPlayerObjective != null) {
                forPlayerObjective.getScore(player.getName()).setScore(kills);
            }
        }
    }
}
