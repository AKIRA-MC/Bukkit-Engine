package fr.akiramc.bukkit.nametag.listener;

import fr.akiramc.bukkit.nametag.EngineNametagHandler;
import fr.akiramc.bukkit.nametag.NametagBoard;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@Getter
public class NametagListener implements Listener {

    private final EngineNametagHandler engineNameTagHandler;

    /**
     * Nametag Listeners.
     *
     * @param engineNameTagHandler instance.
     */
    public NametagListener(EngineNametagHandler engineNameTagHandler) {
        this.engineNameTagHandler = engineNameTagHandler;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.engineNameTagHandler.getBoards().putIfAbsent(event.getPlayer().getUniqueId(),
                new NametagBoard(event.getPlayer(), this.engineNameTagHandler));

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        NametagBoard board = this.engineNameTagHandler.getBoards().get(event.getPlayer().getUniqueId());

        if (board == null) {
            return;
        }

        board.cleanup();
        this.engineNameTagHandler.getBoards().remove(event.getPlayer().getUniqueId());
        event.getPlayer().setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

}
