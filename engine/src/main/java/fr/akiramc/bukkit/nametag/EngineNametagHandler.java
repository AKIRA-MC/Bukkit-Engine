package fr.akiramc.bukkit.nametag;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.nametag.listener.NametagListener;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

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
}
