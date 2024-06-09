package fr.akiramc.bukkit.effect.entity;

import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Represents a fake entity ticker.
 */
public interface FakeEntityTicker {
    /**
     * Called every tick of the fake entity.
     *
     * @param entity  The entity to tick.
     * @param viewers The viewers of the entity.
     */
    void onTick(FakeEntity entity, Collection<Player> viewers);
}
