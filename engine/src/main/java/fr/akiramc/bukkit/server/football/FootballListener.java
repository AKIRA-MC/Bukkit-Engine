package fr.akiramc.bukkit.server.football;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

@RequiredArgsConstructor
public class FootballListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final FootballHandler handler;

    @EventHandler
    public void onUnload(ChunkUnloadEvent event) {
        if (handler.getWrapper() == null) {
            return;
        }

        if (handler.getBall() == null || !handler.getBall().isValid() || handler.getBall().isDead()) {
            return;
        }

        if (event.getChunk().equals(handler.getBall().getLocation().getChunk())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (handler.getWrapper() == null) {
            return;
        }

        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(event.getPlayer());
        if (handler.isPlaying(bukkitPlayer)) {
            handler.removePlayingPlayer(bukkitPlayer);
        }

        if (handler.getLastHitter() == bukkitPlayer) {
            handler.setLastHitter(null);
        }
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        if (handler.getWrapper() == null) {
            return;
        }

        handler.tick(event.getTicks());
    }
}
