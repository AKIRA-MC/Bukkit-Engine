package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Represents a rounded rectangle attribute.
 */
public class RoundRectAttribute extends RectAttribute {
    private int arcWidth = 10;
    private int arcHeight = 10;

    /**
     * @param x1     The x position of the rectangle.
     * @param y1     The y position of the rectangle.
     * @param width  The width of the rectangle.
     * @param height The height of the rectangle.
     */
    public RoundRectAttribute(int x1, int y1, int width, int height) {
        super(x1, y1, width, height);
    }

    /**
     * Sets the width of the arc.
     *
     * @param arcWidth The width of the arc.
     * @return The rounded rectangle attribute.
     */
    public RoundRectAttribute arcWidth(int arcWidth) {
        this.arcWidth = arcWidth;
        return this;
    }

    /**
     * Sets the height of the arc.
     *
     * @param arcHeight The height of the arc.
     * @return The rounded rectangle attribute.
     */
    public RoundRectAttribute arcHeight(int arcHeight) {
        this.arcHeight = arcHeight;
        return this;
    }

    /**
     * Applies the attribute to an image.
     *
     * @param image The image to apply the attribute to.
     */
    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        if (type == RectType.FILLED) {
            graphics.fillRoundRect(x, y, width, height, arcWidth, arcHeight);
        } else {
            graphics.drawRoundRect(x, y, width, height, arcWidth, arcHeight);
        }
        graphics.dispose();
    }
}
