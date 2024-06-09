package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.util.QuadConsumer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;

/**
 * Represents an attribute of a picture entity.
 */
public abstract class Attribute implements PictureAttribute {
    protected int x;
    protected int y;

    private QuadConsumer<PictureFakeEntity, Player, Location, Boolean> interaction;

    /**
     * @param x The x position of the attribute.
     * @param y The y position of the attribute.
     */
    public Attribute(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Sets the interaction of the attribute.
     *
     * @param consumer The consumer to interact with the attribute.
     * @return The attribute.
     */
    public Attribute interaction(QuadConsumer<PictureFakeEntity, Player, Location, Boolean> consumer) {
        interaction = consumer;
        return this;
    }

    /**
     * Applies the attribute to an image.
     *
     * @param image The image to apply the attribute to.
     */
    public abstract void apply(BufferedImage image);

    /**
     * Gets the x position of the attribute.
     *
     * @return The x position of the attribute.
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the y position of the attribute.
     *
     * @return The y position of the attribute.
     */
    public int getY() {
        return y;
    }

    /**
     * Checks if a position is interactable.
     *
     * @param x The x position to check.
     * @param y The y position to check.
     * @return If the position is interactable.
     */
    public boolean isInteractable(int x, int y) {
        return this.x == x && this.y == y;
    }

    /**
     * Called when the attribute is interacted with.
     *
     * @param fakeEntity The fake entity.
     * @param player     The player interacting with the entity.
     * @param location   The location of the entity.
     * @param leftClick  If the player left clicked the entity.
     */
    public void onInteract(PictureFakeEntity fakeEntity, Player player, Location location, boolean leftClick) {
        if (interaction != null) {
            interaction.accept(fakeEntity, player, location, leftClick);
        }
    }
}
