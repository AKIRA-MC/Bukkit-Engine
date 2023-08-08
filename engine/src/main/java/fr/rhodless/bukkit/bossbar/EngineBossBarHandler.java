package fr.rhodless.bukkit.bossbar;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.bossbar.internal.WitherBossBar;
import fr.rhodless.bukkit.event.ServerTickEvent;
import fr.rhodless.bukkit.player.EngineBukkitPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashSet;
import java.util.Set;

/*
 * This file is part of UHC.
 *
 * Copyright © 2019, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineBossBarHandler implements BossBarHandler, Listener {

    private final Set<BossBar> bossBars = new HashSet<>();

    private final BukkitEngine bukkitEngine;

    public EngineBossBarHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        bukkitEngine.getServer().getPluginManager().registerEvents(this, bukkitEngine);
    }

    @Override
    public BossBar createBossBar(String message, float progress, BarColor barColor, BarStyle barStyle) {
        BossBar bossBar = new EngineBossBar(message, progress, barColor, barStyle);
        bossBars.add(bossBar);
        return bossBar;
    }

    @Override
    public Set<BossBar> getBossBars() {
        return bossBars;
    }

    /*
    Internal use
     */
    public void removeBossBar(BossBar bossBar) {
        bossBars.remove(bossBar);
    }

    /*
    Events
     */
    @EventHandler
    public void onServerTick(ServerTickEvent event) {
        if (event.getTicks() % 2 == 0 && !event.isCaughtLateTick()) {
            // Run async
            BukkitAPI.getExecutorService().submit(() -> {
                //synchronized (playerManager.getTiPlayersSyncLock()) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
                    Set<WitherBossBar> internalBossBars = bukkitPlayer.getInternalBossBars();
                    if (internalBossBars.isEmpty()) {
                        continue;
                    }

                    WitherBossBar lastBossBar = null;

                    for (WitherBossBar internalBossBar : internalBossBars) {
                        if (lastBossBar != null) { // There is a previous boss bar
                            if (internalBossBar.isVisible()) { // The previous boss bar is visible
                                lastBossBar.hide(); // Hide the previous boss bar
                            }
                        }

                        lastBossBar = internalBossBar; // The last current boss bar is
                    }

                    if (lastBossBar != null && !lastBossBar.isVisible()) {
                        if (lastBossBar.getParentBossBar().isVisible()) {
                            lastBossBar.show(); // This boss bar should be visible for this player
                        } else {
                            lastBossBar = null; // This boss bar should not be visible for this player
                        }
                    }

                    if (lastBossBar == null && internalBossBars.size() > 1) { // No visible boss bar and more than 1 boss bar
                        for (WitherBossBar internalBossBar : internalBossBars) {
                            if (internalBossBar.getParentBossBar().isVisible()) { // The (hidden) boss bar should be visible
                                lastBossBar = internalBossBar; // This is now the last boss bar
                            }
                        }

                        if (lastBossBar != null) { // There is an (hidden) boss bar
                            lastBossBar.show(); // Show the boss bar to player
                        }
                    }

                    if (lastBossBar != null) { // Last visible boss bar
                        lastBossBar.updateToPlayer(); // Update metadata and location
                    }
                }
                //}
            });
        }
    }
}
