package fr.akiramc.bukkit.event;

import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Represents a server tick event.
 */
public class PlayerFreezeEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player executor;

    private boolean cancelled = false;

    public PlayerFreezeEvent(Player player, Player executor) {
        super(player);
        this.executor = executor;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public Player getExecutor() {
        return executor;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
