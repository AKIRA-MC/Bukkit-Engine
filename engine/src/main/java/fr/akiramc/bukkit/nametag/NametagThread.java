package fr.akiramc.bukkit.nametag;

import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

public class NametagThread {
    private final EngineNametagHandler engineNameTagHandler;

    private int ticks = 0;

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
    public void tick() {
        if (this.engineNameTagHandler.getAdapter() == null) {
            return;
        }
        ticks++;
        for (Player player : Bukkit.getOnlinePlayers()) {
            NametagBoard board = this.engineNameTagHandler.getBoards().get(player.getUniqueId());

            if (board != null) {
                board.update(ticks);
            }
        }
    }
}
