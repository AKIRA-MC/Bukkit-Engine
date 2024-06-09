package fr.akiramc.bukkit.effect.entity.handler;

import org.bukkit.entity.Player;

/**
 * Represents a fake entity visibility handler.
 */
public abstract class FakeEntityVisibilityHandler {
    /**
     * Checks if the fake entity is visible for the player.
     *
     * @param otherPlayer The player to check visibility for.
     * @return If the fake entity is visible for the player.
     */
    public abstract boolean isVisibleFor(Player otherPlayer);
}
