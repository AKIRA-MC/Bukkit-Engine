package fr.rhodless.bukkit.server;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.event.ServerTickEvent;
import fr.rhodless.bukkit.util.nms.access.NMS;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ServerHandler {
    private int ticks = 1;
    private int realTicks = 1;
    private boolean caughtLateTick;
    private int ticksExcessTime;
    private long lastTickTime;

    private final BukkitEngine bukkitEngine;

    public ServerHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        Bukkit.getScheduler().runTaskTimer(bukkitEngine, () -> {
            long time = System.currentTimeMillis();
            long lastTickDiff = (ticks == 1) ? 0L : (time - lastTickTime);

            lastTickTime = time;

            if (lastTickDiff > 50L) {
                ticksExcessTime += lastTickDiff - 50L;
                if (ticksExcessTime > 1000) {
                    ticksExcessTime = 1000;
                }
            }

            ++realTicks;

            while (true) {
                bukkitEngine.getServer().getPluginManager().callEvent(new ServerTickEvent(ticks, caughtLateTick));

                ++ticks;

                if (ticksExcessTime < 50) {
                    break;
                }

                caughtLateTick = true;
                ticksExcessTime -= 50;

                // Catch players no damage ticks
                for (Player player : Bukkit.getOnlinePlayers()) {
                    NMS.getPlayerAccess().decreaseNoDamageTicks(player);
                }
            }

            caughtLateTick = false;

            // Scoreboard ticking (async)
            BukkitAPI.getExecutorService().execute(() -> bukkitEngine.getScoreboardHandler().tick(ticks));
        }, 1L, 1L);
    }
}
