package fr.akiramc.bukkit.effect.entity.handler;

/**
 * Represents a fake entity move handler.
 */
public interface FakeEntityMoveHandler {
    /**
     * Called when the fake entity should move.
     *
     * @return If the fake entity should be removed.
     */
    boolean onTick();
}
