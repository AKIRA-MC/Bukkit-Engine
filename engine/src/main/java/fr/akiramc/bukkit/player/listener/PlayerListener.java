package fr.akiramc.bukkit.player.listener;

import fr.akiramc.bukkit.BukkitEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;

@RequiredArgsConstructor
public class PlayerListener implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onKick(PlayerKickEvent event) {
        if (event.getReason().equals("disconnect.spam")) {
            event.setCancelled(true);
        }
    }
}
