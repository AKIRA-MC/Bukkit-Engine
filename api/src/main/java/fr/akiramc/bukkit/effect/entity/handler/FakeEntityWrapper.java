package fr.akiramc.bukkit.effect.entity.handler;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Represents a fake entity wrapper.
 */
public abstract class FakeEntityWrapper {
    /**
     * Called when the fake entity should be shown.
     *
     * @param entity  The fake entity.
     * @param viewers The viewers of the fake entity.
     */
    public abstract void onShow(FakeEntity entity, Collection<Player> viewers);

    /**
     * Called when the fake entity should be hidden.
     *
     * @param entity  The fake entity.
     * @param viewers The viewers of the fake entity.
     */
    public abstract void onHide(FakeEntity entity, Collection<Player> viewers);

    /**
     * Called when the fake entity should be moved.
     *
     * @param entity  The fake entity.
     * @param viewers The viewers of the fake entity.
     * @param from    The location the fake entity moved from.
     */
    public abstract void onMove(FakeEntity entity, Collection<Player> viewers, Location from);

    /**
     * Called when the fake entity should be teleported.
     *
     * @param entity  The fake entity.
     * @param viewers The viewers of the fake entity.
     * @param from    The location the fake entity teleported from.
     */
    public abstract void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from);
}
