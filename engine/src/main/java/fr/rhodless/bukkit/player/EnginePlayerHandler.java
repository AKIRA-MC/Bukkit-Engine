package fr.rhodless.bukkit.player;

import fr.rhodless.bukkit.BukkitEngine;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EnginePlayerHandler implements PlayerHandler {
    private final BukkitEngine bukkitEngine;
    private final Map<UUID, EngineBukkitPlayer> players = new HashMap<>();

    public EnginePlayerHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    @Override
    public EngineBukkitPlayer getPlayer(Player player) {
        if (!players.containsKey(player.getUniqueId())) {
            players.put(player.getUniqueId(), new EngineBukkitPlayer(player));
        }

        return players.get(player.getUniqueId());
    }

    @Override
    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }
}
