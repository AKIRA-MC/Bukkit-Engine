package fr.akiramc.bukkit.effect.entity.handler;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Represents a ticking fake entity handler.
 */
public interface TickingFakeEntityHandler {
    /**
     * Called when the fake entity should tick.
     *
     * @param fakeEntity The fake entity.
     * @param viewers    The viewers of the fake entity.
     */
    void onTick(FakeEntity fakeEntity, Collection<Player> viewers);
}
