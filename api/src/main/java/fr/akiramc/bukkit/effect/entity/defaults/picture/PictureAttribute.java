package fr.akiramc.bukkit.effect.entity.defaults.picture;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;

/**
 * Represents an attribute of a picture entity.
 */
public interface PictureAttribute {
    /**
     * Gets the x position of the attribute.
     *
     * @return The x position of the attribute.
     */
    int getX();

    /**
     * Gets the y position of the attribute.
     *
     * @return The y position of the attribute.
     */
    int getY();

    /**
     * Applies the attribute to an image.
     *
     * @param image The image to apply the attribute to.
     */
    void apply(BufferedImage image);

    /**
     * Checks if the position is interactable.
     *
     * @param x The x position to check.
     * @param y The y position to check.
     * @return If the position is interactable.
     */
    boolean isInteractable(int x, int y);

    /**
     * Sets the interaction of the attribute.
     *
     * @param fakeEntity The fake entity.
     * @param player     The player interacting with the entity.
     * @param location   The location of the entity.
     * @param leftClick  If the interaction was a left click.
     */
    void onInteract(PictureFakeEntity fakeEntity, Player player, Location location, boolean leftClick);
}
