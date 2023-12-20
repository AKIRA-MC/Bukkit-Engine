package fr.akiramc.bukkit.event;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;

public class ServerTickEvent extends ServerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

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
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public int getTicks() {
        return ticks;
    }

    public boolean isCaughtLateTick() {
        return caughtLateTick;
    }
}
