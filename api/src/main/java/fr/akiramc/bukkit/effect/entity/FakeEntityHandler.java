package fr.akiramc.bukkit.effect.entity;

import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HologramFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;

import java.awt.image.BufferedImage;

/**
 * This interface is used to spawn fake entities.
 */
public interface FakeEntityHandler {
    /**
     * Spawns a fake entity at a given location.
     *
     * @param entityHandler The entity handler to spawn.
     * @param at            The location to spawn the entity at.
     * @return The spawned entity.
     */
    FakeEntity spawnEntity(FakeEntityWrapper entityHandler, Location at);

    /**
     * Spawns a bukkit fake entity at a given location.
     *
     * @param entityType The type of entity to spawn.
     * @param at         The location to spawn the entity at.
     * @return The spawned entity.
     */
    BukkitFakeEntity spawnBukkitEntity(EntityType entityType, Location at);

    /**
     * Spawns a hologram at a given location.
     *
     * @param at   The location to spawn the entity at.
     * @param text The text of the hologram.
     * @return The spawned hologram.
     */
    HologramFakeEntity spawnHologram(Location at, String text);

    /**
     * Spawns a human entity at a given location.
     *
     * @param at The location to spawn the entity at.
     * @return The spawned human entity.
     */
    HumanFakeEntity spawnHumanEntity(Location at);

    /**
     * Spawns a picture entity at a given location.
     *
     * @param at                The location to spawn the entity at.
     * @param facing            The facing of the picture entity.
     * @param image             The image to display.
     * @param x                 The x offset of the image.
     * @param y                 The y offset of the image.
     * @param visibilityHandler The visibility handler of the picture entity.
     * @return The spawned picture entity.
     */
    PictureFakeEntity spawnPictureEntity(Location at, BlockFace facing, BufferedImage image, int x, int y,
                                         FakeEntityVisibilityHandler visibilityHandler);
}
