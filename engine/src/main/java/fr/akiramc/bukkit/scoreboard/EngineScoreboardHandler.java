package fr.akiramc.bukkit.scoreboard;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.scoreboard.animation.FancyIp;
import fr.akiramc.bukkit.scoreboard.options.EngineScoreboardOptions;
import fr.akiramc.bukkit.scoreboard.sidebar.EngineSidebar;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;

public class EngineScoreboardHandler implements ScoreboardHandler {
    private final BukkitEngine bukkitEngine;
    private final Map<UUID, EngineSidebar> sidebarByWorld = new HashMap<>();
    private final FancyIp fancyIp = new FancyIp();
    private final Object scoreboardLock = new Object();
    public Map<UUID, EngineScoreboardOptions> optionsByWorld = new HashMap<>();
    @Getter
    private String domainDisplay = ChatColor.YELLOW + FancyIp.IP_TEXT;

    public EngineScoreboardHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    @Override
    public EngineSidebar getSidebar(World world) {
        synchronized (scoreboardLock) {
            EngineSidebar sidebar = sidebarByWorld.get(world.getUID());
            if (sidebar == null) {
                sidebar = new EngineSidebar(bukkitEngine, this);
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
