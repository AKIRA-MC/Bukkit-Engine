package fr.akiramc.bukkit.nametag;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.nametag.listener.NametagListener;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class EngineNametagHandler implements NametagHandler {
    private BukkitEngine bukkitEngine;

    private NametagAdapter adapter;
    private NametagThread thread;
    private NametagListener listeners;

    private Map<UUID, NametagBoard> boards;
    private long ticks = 2;
    private boolean hook = false;

    /**
     * Nametag Handler.
     *
     * @param bukkitEngine instance.
     */
    public EngineNametagHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
        this.boards = new ConcurrentHashMap<>();
    }

    @Override
    public void registerAdapter(NametagAdapter adapter) {
        this.adapter = adapter;

        if (!this.hook) {
            this.setup();
        }
    }

    public void setup() {
        // Register Events.
        this.hook = true;

        this.listeners = new NametagListener(this);
        this.bukkitEngine.getServer().getPluginManager().registerEvents(this.listeners, this.bukkitEngine);

        for (Player player : Bukkit.getOnlinePlayers()) {
            this.boards.putIfAbsent(player.getUniqueId(), new NametagBoard(player, this));
        }

        this.thread = new NametagThread(this);
    }

    public void cleanup() {
        // Unregister Thread.
        if (this.thread != null) {
            this.thread.interrupt();
            this.thread = null;
        }

        // Unregister Listeners.
        if (this.listeners != null) {
            HandlerList.unregisterAll(this.listeners);
            this.listeners = null;
        }

        // Destroy boards.
        for (UUID uuid : getBoards().keySet()) {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null || !player.isOnline()) {
                continue;
            }

            this.boards.remove(uuid);
            if (!this.hook) {
                player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
            }
        }
    }
}
