package fr.akiramc.bukkit.nametag;

import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

public class NametagThread {
    private final EngineNametagHandler engineNameTagHandler;

    /**
     * Nametag Thread.
     *
     * @param engineNameTagHandler instance.
     */
    public NametagThread(EngineNametagHandler engineNameTagHandler) {
        this.engineNameTagHandler = engineNameTagHandler;

        engineNameTagHandler.getBukkitEngine().getExecutorService().scheduleAtFixedRate(this::tick, 0, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Thread Tick Logic.
     */
    private void tick() {
        if (this.engineNameTagHandler.getAdapter() == null) {
            return;
        }

        for (Player player : this.engineNameTagHandler.getBukkitEngine().getServer().getOnlinePlayers()) {
            NametagBoard board = this.engineNameTagHandler.getBoards().get(player.getUniqueId());

            if (board != null) {
                board.update();
            }
        }
    }
}
