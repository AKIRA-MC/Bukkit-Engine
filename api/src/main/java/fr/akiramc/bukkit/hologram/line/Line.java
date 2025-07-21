package fr.akiramc.bukkit.hologram.line;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import org.bukkit.Location;

/**
 * Represents a line in a hologram.
 *
 * @param <T> The type of the fake entity.
 */
public abstract class Line<T extends FakeEntity> {
    protected T fakeEntity;

    protected FakeEntityVisibilityHandler visibilityHandler;
    protected FakeEntityInteractionHandler interactionHandler;

    /**
     * Creates the line.
     *
     * @param hologram The hologram.
     * @param location The location of the line.
     */
    public void create(Hologram hologram, Location location) {
        fakeEntity.setInteractionHandler(interactionHandler != null ? interactionHandler : hologram.getGlobalInteractionHandler());
        fakeEntity.setVisibilityHandler(visibilityHandler != null ? visibilityHandler : hologram.getGlobalVisibilityHandler());
    }

    /**
     * Teleports the line to a location.
     *
     * @param location The location to teleport the line to.
     */
    public void teleport(Location location) {
        fakeEntity.teleport(location);
    }

    /**
     * Sets the visibility handler.
     *
     * @param visibilityHandler The visibility handler.
     * @param override          If the visibility handler should be overridden.
     */
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler, boolean override) {
        if (override) {
            this.visibilityHandler = visibilityHandler;
        }
        if (isCreated()) {
            fakeEntity.setVisibilityHandler(visibilityHandler);
        }
    }

    /**
     * Sets the interaction handler.
     *
     * @param interactionHandler The interaction handler.
     * @param override           If the interaction handler should be overridden.
     */
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler, boolean override) {
        if (override) {
            this.interactionHandler = interactionHandler;
        }
        if (isCreated()) {
            fakeEntity.setInteractionHandler(interactionHandler);
        }
    }

    /**
     * Gets the visibility handler.
     *
     * @return The visibility handler.
     */
    public FakeEntityVisibilityHandler getVisibilityHandler() {
        return visibilityHandler;
    }

    /**
     * Sets the visibility handler.
     *
     * @param visibilityHandler The visibility handler.
     */
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
        setVisibilityHandler(visibilityHandler, true);
    }

    /**
     * Gets the interaction handler.
     *
     * @return The interaction handler.
     */
    public FakeEntityInteractionHandler getInteractionHandler() {
        return interactionHandler;
    }

    /**
     * Sets the interaction handler.
     *
     * @param interactionHandler The interaction handler.
     */
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
        setInteractionHandler(interactionHandler, true);
    }

    /**
     * Removes the line.
     */
    public void remove() {
        fakeEntity.remove();
        fakeEntity = null;
        visibilityHandler = null;
        interactionHandler = null;
    }

    /**
     * Gets the fake entity.
     *
     * @return The fake entity.
     */
    public T getFakeEntity() {
        return fakeEntity;
    }

    /**
     * Checks if the line is created.
     *
     * @return If the line is created.
     */
    public boolean isCreated() {
        return fakeEntity != null;
    }

    /**
     * Gets the height of the line.
     *
     * @return The height of the line.
     */
    public double getLineHeight() {
        return 0.28D;
    }
}
