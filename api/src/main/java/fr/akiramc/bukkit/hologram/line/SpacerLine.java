package fr.akiramc.bukkit.hologram.line;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import org.bukkit.Location;

/**
 * Represents a line in a hologram that is used as a spacer.
 */
public class SpacerLine extends Line<FakeEntity> {
    private final double height;

    public SpacerLine(double height) {
        this.height = height;
    }

    /**
     * Create a new spacer line, small enough to signal a minor division.
     *
     * @return New SpacerLine
     */
    public static SpacerLine createSmall() {
        return new SpacerLine(0.1);
    }

    /**
     * Create a new spacer line, as tall as one <code>TextLine</code>.
     *
     * @return New SpacerLine
     */
    public static SpacerLine createLarge() {
        return new SpacerLine(0.3);
    }

    /**
     * Create a new spacer line.
     *
     * @param hologram The hologram.
     * @param location The location of the line.
     */
    @Override
    public void create(Hologram hologram, Location location) {
    }

    /**
     * Teleports the line to a location.
     *
     * @param location The location to teleport the line to.
     */
    @Override
    public void teleport(Location location) {
    }

    /**
     * Sets the visibility handler.
     *
     * @param visibilityHandler The visibility handler.
     */
    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
    }

    /**
     * Sets the visibility handler.
     *
     * @param visibilityHandler The visibility handler.
     * @param override          If the visibility handler should be overridden.
     */
    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler, boolean override) {
    }

    /**
     * Sets the interaction handler.
     *
     * @param interactionHandler The interaction handler.
     */
    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
    }

    /**
     * Sets the interaction handler.
     *
     * @param interactionHandler The interaction handler.
     * @param override           If the interaction handler should be overridden.
     */
    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler, boolean override) {
    }

    /**
     * Gets the visibility handler.
     */
    @Override
    public void remove() {
    }

    /**
     * Gets the visibility handler.
     *
     * @return If the line is created.
     */
    @Override
    public boolean isCreated() {
        return true;
    }

    /**
     * Gets the height of the line.
     *
     * @return The height of the line.
     */
    @Override
    public double getLineHeight() {
        return height;
    }
}
