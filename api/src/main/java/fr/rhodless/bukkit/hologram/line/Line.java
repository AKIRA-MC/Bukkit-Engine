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
public abstract class Line<T extends FakeEntity> {

    protected T fakeEntity;

    protected FakeEntityVisibilityHandler visibilityHandler;

    protected FakeEntityInteractionHandler interactionHandler;

    public void create(Hologram hologram, Location location) {
        fakeEntity.setVisibilityHandler(visibilityHandler != null ? visibilityHandler : hologram.getGlobalVisibilityHandler());
        fakeEntity.setInteractionHandler(interactionHandler != null ? interactionHandler : hologram.getGlobalInteractionHandler());
    }

    public void teleport(Location location) {
        fakeEntity.teleport(location);
    }

    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
        setVisibilityHandler(visibilityHandler, true);
    }

    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler, boolean override) {
        if (override) {
            this.visibilityHandler = visibilityHandler;
        }
        if (isCreated()) {
            fakeEntity.setVisibilityHandler(visibilityHandler);
        }
    }

    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
        setInteractionHandler(interactionHandler, true);
    }

    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler, boolean override) {
        if (override) {
            this.interactionHandler = interactionHandler;
        }
        if (isCreated()) {
            fakeEntity.setInteractionHandler(interactionHandler);
        }
    }

    public FakeEntityVisibilityHandler getVisibilityHandler() {
        return visibilityHandler;
    }

    public FakeEntityInteractionHandler getInteractionHandler() {
        return interactionHandler;
    }

    public void remove() {
        fakeEntity.remove();
        fakeEntity = null;
        visibilityHandler = null;
        interactionHandler = null;
    }

    public T getFakeEntity() {
        return fakeEntity;
    }

    public boolean isCreated() {
        return fakeEntity != null;
    }

    public double getLineHeight() {
        return 0.3D;
    }
}
