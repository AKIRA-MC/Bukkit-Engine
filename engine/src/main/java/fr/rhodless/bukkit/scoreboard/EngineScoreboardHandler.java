package fr.rhodless.bukkit.scoreboard;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.scoreboard.ip.FancyIp;
import fr.rhodless.bukkit.scoreboard.options.EngineScoreboardOptions;
import fr.rhodless.bukkit.scoreboard.sidebar.EngineSidebar;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineScoreboardHandler implements ScoreboardHandler {
    private final BukkitEngine bukkitEngine;

    public Map<UUID, EngineScoreboardOptions> optionsByWorld = new HashMap<>();

    private final Map<UUID, EngineSidebar> sidebarByWorld = new HashMap<>();

    private final FancyIp fancyIp = new FancyIp();

    @Getter
    private String domainDisplay = ChatColor.YELLOW + "play.akiramc.fr";

    private final Object scoreboardLock = new Object();

    public EngineScoreboardHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    @Override
    public EngineSidebar getSidebar(World world) {
        synchronized (scoreboardLock) {
            EngineSidebar sidebar = sidebarByWorld.get(world.getUID());
            if (sidebar == null) {
                sidebar = new EngineSidebar(this);
                sidebarByWorld.put(world.getUID(), sidebar);
            }
            return sidebar;
        }
    }

    @Override
    public void setSidebarMirror(World from, World to) {
        sidebarByWorld.put(to.getUID(), getSidebar(from));
    }

    @Override
    public void removeSidebar(World world, boolean updatePlayerDisplay) {
        synchronized (scoreboardLock) {
            EngineSidebar sidebar = sidebarByWorld.remove(world.getUID());
            if (sidebar != null) {
                sidebar.remove(world.getUID(), updatePlayerDisplay);
            }
        }
    }

    public void onPlayerJoin(Player player) {
        onPlayerChangeWorld(player);
    }

    public void onPlayerChangeWorld(Player player) {
        synchronized (scoreboardLock) {
            UUID worldUID = player.getWorld().getUID();

            EngineSidebar sidebar = sidebarByWorld.get(worldUID);
            if (sidebar != null) {
                sidebar.update(player);
            }

            EngineScoreboardOptions options = optionsByWorld.get(worldUID);
            if (options != null) {
                options.update(player);
            }
        }
    }

    public void tick(int ticks) {
        synchronized (scoreboardLock) {
            if (ticks % 2 == 0) {
                domainDisplay = fancyIp.getIpWithEffect();
            }

            Map<EngineSidebar, Set<UUID>> sidebarTick = new HashMap<>();

            for (Map.Entry<UUID, EngineSidebar> entry : sidebarByWorld.entrySet()) {
                Set<UUID> uuid = sidebarTick.computeIfAbsent(entry.getValue(), k -> new HashSet<>());
                uuid.add(entry.getKey());
            }

            for (Map.Entry<EngineSidebar, Set<UUID>> entry : sidebarTick.entrySet()) {
                entry.getKey().tick(entry.getValue(), ticks);
            }
        }
    }
}
