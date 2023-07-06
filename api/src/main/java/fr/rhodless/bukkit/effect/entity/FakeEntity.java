package fr.rhodless.bukkit.effect.entity;

import fr.rhodless.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityMoveHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface FakeEntity {

    int getEntityId();

    Location getLocation();

    Location getRealLocation();

    void teleport(Location location);

    void move(Vector vector, float yaw, float pitch);

    void move(Location location);

    int getLivingTicks();

    int getMaxLivingTicks();

    void setMaxLivingTicks(int maxLivingTicks);

    void setBoundingBox(boolean boundingBox);

    boolean hasBoundingBox();

    boolean isAlive();

    void remove();

    FakeEntityTrackerProperties getTrackerProperties();

    void setInteractionHandler(FakeEntityInteractionHandler interactionHandler);

    void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler);

    FakeEntityMoveHandler getMoveHandler();

    void setMoveHandler(FakeEntityMoveHandler moveHandler);

    boolean isVisibleFor(Player player);

    void updateDisplayFor(Player player);

    void addTicker(FakeEntityTicker ticker);

    boolean removeTicker(FakeEntityTicker ticker);
}
