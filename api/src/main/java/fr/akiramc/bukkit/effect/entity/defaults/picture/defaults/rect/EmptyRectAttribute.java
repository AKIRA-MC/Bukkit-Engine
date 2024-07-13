package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import java.awt.image.BufferedImage;

/**
 * Represents a rectangle attribute.
 */
public class EmptyRectAttribute extends RectAttribute {
    /**
     * @param x      The x position of the rectangle.
     * @param y      The y position of the rectangle.
     * @param width  The width of the rectangle.
     * @param height The height of the rectangle.
     */
    public EmptyRectAttribute(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Returns the color of the rectangle.
     *
     * @param image The image to apply the attribute to.
     */
    @Override
    public void apply(BufferedImage image) {
        // Do nothing
    }
}
