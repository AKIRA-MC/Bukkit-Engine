package fr.akiramc.bukkit.event;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;

/**
 * Represents a server tick event.
 */
public class ServerTickEvent extends ServerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private final int ticks;
    private final boolean caughtLateTick;

    /**
     * @param ticks The amount of ticks.
     */
    public ServerTickEvent(int ticks) {
        this(ticks, false);
    }

    /**
     * @param ticks          The amount of ticks.
     * @param caughtLateTick If the tick was caught late.
     */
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

    /**
     * Gets the amount of ticks.
     *
     * @return The amount of ticks.
     */
    public int getTicks() {
        return ticks;
    }

    /**
     * If the tick was caught late.
     *
     * @return If the tick was caught late.
     */
    public boolean isCaughtLateTick() {
        return caughtLateTick;
    }
}
