package fr.akiramc.bukkit.effect.entity;

import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityMoveHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public interface FakeEntity {

    int getEntityId();

    Location getLocation();

    Location getRealLocation();

    void teleport(Location location);

    void setLocation(Location location);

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
