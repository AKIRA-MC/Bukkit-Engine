package fr.rhodless.bukkit.effect.entity;

import com.google.common.base.Preconditions;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityMoveHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityWrapper;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.*;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineFakeEntity implements FakeEntity {

    private final int entityId;

    private final EngineFakeEntityTrackerProperties trackerProperties = new EngineFakeEntityTrackerProperties();

    private final Set<Player> viewers = new HashSet<>();

    private FakeEntityWrapper entityHandler;
    private FakeEntityInteractionHandler interactionHandler;
    private FakeEntityVisibilityHandler visibilityHandler;
    private FakeEntityMoveHandler moveHandler;

    private List<FakeEntityTicker> entityTickers;

    public int livingTicks;
    public int maxLivingTicks;

    private Location location;

    public Location prevLocation;
    public Location transformedLocation;

    boolean boundingBox = true;

    public boolean locationUpdated;
    public boolean needToMove;

    private boolean alive = true;

    public EngineFakeEntity(int entityId, Location location) {
        this.entityId = entityId;
        if (location != null) {
            prevLocation = location;
            teleport(location);
        }
    }

    public EngineFakeEntity(int entityId, FakeEntityWrapper entityHandler, Location location) {
        this.entityId = entityId;
        this.entityHandler = entityHandler;
        if (location != null) {
            prevLocation = location;
            teleport(location);
        }
    }

    @Override
    public int getEntityId() {
        return entityId;
    }

    @Override
    public Location getLocation() {
        return location;
    }

    @Override
    public Location getRealLocation() {
        return transformedLocation;
    }

    @Override
    public void teleport(Location location) {
        Location transformedLocation = transformLocation(location);
        if (!transformedLocation.equals(this.transformedLocation)) {
            this.location = location.clone();
            this.transformedLocation = transformedLocation;
            locationUpdated = true;
        }
    }

    @Override
    public void move(Vector vector, float yaw, float pitch) {
        Location newLocation = transformedLocation.clone().add(vector);
        newLocation.setYaw(yaw);
        newLocation.setPitch(pitch);

        if (newLocation.distance(transformedLocation) > 7) {
            System.out.println("DEBUG / WARNING - Moving an entity to more than 8 blocks!");
            teleport(newLocation);
            return;
        }

        Location transformedLocation = transformLocation(newLocation);
        if (!transformedLocation.equals(this.transformedLocation)) {
            location = newLocation.clone();
            this.transformedLocation = transformedLocation;
            locationUpdated = true;
            needToMove = true;
        }
    }

    @Override
    public void move(Location location) {
        teleport(location);

        if (location.distanceSquared(transformedLocation) <= 16) {
            needToMove = true;
        } else {
            System.out.println("DEBUG / WARNING - Moving an entity to more than 4 blocks!");
        }
    }

    @Override
    public int getLivingTicks() {
        return livingTicks;
    }

    @Override
    public int getMaxLivingTicks() {
        return maxLivingTicks;
    }

    @Override
    public void setMaxLivingTicks(int maxLivingTicks) {
        Preconditions.checkArgument(maxLivingTicks >= 0, "maxLivingTicks >= 0");
        this.maxLivingTicks = maxLivingTicks;
    }

    @Override
    public void setBoundingBox(boolean boundingBox) {
        this.boundingBox = boundingBox;
    }

    @Override
    public boolean hasBoundingBox() {
        return boundingBox;
    }

    @Override
    public boolean isAlive() {
        return (maxLivingTicks == 0 || livingTicks < maxLivingTicks) && alive;
    }

    @Override
    public void remove() {
        alive = false;
    }

    public FakeEntityWrapper getEntityHandler() {
        return entityHandler;
    }

    public void setEntityHandler(FakeEntityWrapper entityHandler) {
        this.entityHandler = entityHandler;
    }

    @Override
    public void addTicker(FakeEntityTicker ticker) {
        Preconditions.checkNotNull(ticker);
        if (entityTickers == null) {
            entityTickers = new ArrayList<>(1);
        }
        entityTickers.add(ticker);
    }

    @Override
    public boolean removeTicker(FakeEntityTicker ticker) {
        Preconditions.checkNotNull(ticker);
        try {
            return entityTickers != null && entityTickers.remove(ticker);
        } finally {
            if (entityTickers != null && entityTickers.isEmpty()) {
                entityTickers = null;
            }
        }
    }

    public List<FakeEntityTicker> getTickers() {
        return entityTickers;
    }

    public FakeEntityInteractionHandler getInteractionHandler() {
        return interactionHandler;
    }

    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
        this.interactionHandler = interactionHandler;
    }

    public FakeEntityVisibilityHandler getVisibilityHandler() {
        return visibilityHandler;
    }

    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
        this.visibilityHandler = visibilityHandler;
    }

    @Override
    public FakeEntityMoveHandler getMoveHandler() {
        return moveHandler;
    }

    @Override
    public void setMoveHandler(FakeEntityMoveHandler moveHandler) {
        this.moveHandler = moveHandler;
    }

    @Override
    public boolean isVisibleFor(Player player) {
        return visibilityHandler == null || visibilityHandler.isVisibleFor(player);
    }

    @Override
    public void updateDisplayFor(Player player) {
    }

    @Override
    public EngineFakeEntityTrackerProperties getTrackerProperties() {
        return trackerProperties;
    }

    public Collection<Player> getViewers() {
        return viewers;
    }

    public Location transformLocation(Location old) {
        return old;
    }
}
