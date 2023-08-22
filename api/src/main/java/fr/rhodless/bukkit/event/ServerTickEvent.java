package fr.rhodless.bukkit.event;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;

public class ServerTickEvent extends ServerEvent {

    private static final HandlerList handlers = new HandlerList();

    private final int ticks;
    private final boolean caughtLateTick;

    public ServerTickEvent(int ticks) {
        this(ticks, false);
    }

    public ServerTickEvent(int ticks, boolean caughtLateTick) {
        this.ticks = ticks;
        this.caughtLateTick = caughtLateTick;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public int getTicks() {
        return ticks;
    }

    public boolean isCaughtLateTick() {
        return caughtLateTick;
    }
}
