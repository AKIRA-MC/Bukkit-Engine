package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.Attribute;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Represents a rectangle attribute.
 */
public class RectAttribute extends Attribute {
    protected final int width;
    protected final int height;

    protected Color color = Color.BLACK;
    protected RectType type = RectType.OUTLINE;

    /**
     * @param x      The x position of the rectangle.
     * @param y      The y position of the rectangle.
     * @param width  The width of the rectangle.
     * @param height The height of the rectangle.
     */
    public RectAttribute(int x, int y, int width, int height) {
        super(x, y);
        this.width = Math.min(width, 128);
        this.height = Math.min(height, 128);
    }

    /**
     * Sets the color of the rectangle.
     *
     * @param color The color of the rectangle.
     * @return The rectangle attribute.
     */
    public RectAttribute color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * Sets the type of the rectangle.
     *
     * @param type The type of the rectangle.
     * @return The rectangle attribute.
     */
    public RectAttribute type(RectType type) {
        this.type = type;
        return this;
    }

    /**
     * Checks if a position is interactable.
     *
     * @param x The x position to check.
     * @param y The y position to check.
     * @return If the position is interactable.
     */
    @Override
    public boolean isInteractable(int x, int y) {
        int adjustedX = this.x - 5;
        int adjustedY = this.y - 5;
        int adjustedWidth = this.width + 5;
        int adjustedHeight = this.height + 5;

        if (type == RectType.FILLED) {
            return x >= adjustedX && x <= adjustedX + adjustedWidth && y >= adjustedY && y <= adjustedY + adjustedHeight;
        }

        return (x >= adjustedX && x <= adjustedX + adjustedWidth && (y == adjustedY || y == adjustedY + adjustedHeight))
                || (y >= adjustedY && y <= adjustedY + adjustedHeight && (x == adjustedX || x == adjustedX + adjustedWidth));
    }

    /**
     * Returns the width of the rectangle.
     *
     * @return The width of the rectangle.
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the height of the rectangle.
     *
     * @return The height of the rectangle.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the color of the rectangle.
     *
     * @param image The image to apply the attribute to.
     */
    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        if (type == RectType.FILLED) {
            graphics.fillRect(x, y, width, height);
        } else {
            graphics.drawRect(x, y, width, height);
        }
        graphics.dispose();
    }
}
