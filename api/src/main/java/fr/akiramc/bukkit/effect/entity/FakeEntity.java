package fr.akiramc.bukkit.effect.entity;

import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityMoveHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntitySpawnHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/**
 * This interface represents a fake entity.
 */
public interface FakeEntity {
    /**
     * Get the entity id of the fake entity.
     *
     * @return The entity id of the fake entity.
     */
    int getEntityId();

    /**
     * Get the relative location of the fake entity.
     *
     * @return The location of the fake entity.
     */
    Location getLocation();

    /**
     * Get the real location of the fake entity.
     *
     * @return The real location of the fake entity.
     */
    Location getRealLocation();

    /**
     * Teleport the fake entity to a location.
     *
     * @param location The location to teleport the fake entity to.
     */
    void teleport(Location location);

    /**
     * Set the location of the fake entity.
     *
     * @param location The location to set the fake entity to.
     */
    void setLocation(Location location);

    /**
     * Move the entity by a vector.
     *
     * @param vector The vector to move the entity by.
     * @param yaw    The yaw to set the entity to.
     * @param pitch  The pitch to set the entity to.
     */
    void move(Vector vector, float yaw, float pitch);

    /**
     * Move the entity to a location.
     *
     * @param location The location to move the entity to.
     */
    @Deprecated
    void move(Location location);

    /**
     * Returns the living tick of the fake entity.
     *
     * @return The living tick of the fake entity.
     */
    int getLivingTicks();

    /**
     * Returns the maximum living tick of the fake entity.
     *
     * @return The maximum living ticks of the fake entity.
     */
    int getMaxLivingTicks();

    /**
     * Set the maximum living tick of the fake entity.
     *
     * @param maxLivingTicks The maximum living ticks of the fake entity.
     */
    void setMaxLivingTicks(int maxLivingTicks);

    /**
     * Returns the name of the fake entity.
     *
     * @param boundingBox The bounding box of the fake entity.
     */
    void setBoundingBox(boolean boundingBox);

    /**
     * Returns whether the fake entity has a bounding box.
     *
     * @return Whether the fake entity has a bounding box.
     */
    boolean hasBoundingBox();

    /**
     * Returns if the entity is alive.
     *
     * @return If the entity is alive
     */
    boolean isAlive();

    /**
     * Removes the fake entity.
     */
    void remove();

    /**
     * Returns the tracker properties of the fake entity.
     *
     * @return The tracker properties of the fake entity.
     */
    FakeEntityTrackerProperties getTrackerProperties();

    /**
     * Defines the tracker properties of the fake entity.
     *
     * @param interactionHandler The interaction handler to set.
     */
    void setInteractionHandler(FakeEntityInteractionHandler interactionHandler);

    void setSpawnHander(FakeEntitySpawnHandler spawnHandler);

    /**
     * Defines the visibility handler of the fake entity.
     *
     * @param visibilityHandler The visibility handler to set.
     */
    void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler);

    /**
     * Returns the visibility handler of the fake entity.
     *
     * @return The move handler of the fake entity.
     */
    FakeEntityMoveHandler getMoveHandler();

    /**
     * Defines the move handler of the fake entity.
     *
     * @param moveHandler The move handler to set.
     */
    void setMoveHandler(FakeEntityMoveHandler moveHandler);

    /**
     * Returns if the fake entity is visible for a player.
     *
     * @param player The player to check the visibility for.
     * @return Whether the fake entity is visible for the player.
     */
    boolean isVisibleFor(Player player);

    /**
     * Updates the display for a player.
     *
     * @param player The player to update the display for.
     */
    void updateDisplayFor(Player player);

    /**
     * Adds a fake entity ticker to the fake entity.
     *
     * @param ticker The ticker to add.
     */
    void addTicker(FakeEntityTicker ticker);

    /**
     * Removes a fake entity ticker from the fake entity.
     *
     * @param ticker The ticker to remove.
     * @return Whether the ticker was removed.
     */
    boolean removeTicker(FakeEntityTicker ticker);
}
