package fr.rhodless.bukkit.hologram.line;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.rhodless.bukkit.hologram.Hologram;
import org.bukkit.Location;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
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

    @Override
    public void create(Hologram hologram, Location location) {
    }

    @Override
    public void teleport(Location location) {
    }

    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
    }

    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler, boolean override) {
    }

    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
    }

    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler, boolean override) {
    }

    @Override
    public void remove() {
    }

    @Override
    public boolean isCreated() {
        return true;
    }

    @Override
    public double getLineHeight() {
        return height;
    }
}
