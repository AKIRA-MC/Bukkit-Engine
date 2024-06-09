package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Represents a line attribute of a picture entity.
 */
public class LineAttribute extends Attribute {
    private final int x2;
    private final int y2;
    private Color color = Color.BLACK;

    /**
     * @param x1 The x position of the line.
     * @param y1 The y position of the line.
     * @param x2 The x position of the line.
     * @param y2 The y position of the line.
     */
    public LineAttribute(int x1, int y1, int x2, int y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * Sets the color of the line.
     *
     * @param color The color of the line.
     * @return The line attribute.
     */
    public LineAttribute color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * Applies the attribute to an image.
     *
     * @param x The x position to check.
     * @param y The y position to check.
     * @return If the position is interactable.
     */
    @Override
    public boolean isInteractable(int x, int y) {
        return x >= this.x && x <= this.x2 && y >= this.y && y <= this.y2;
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
        graphics.drawLine(x, y, x2, y2);
        graphics.dispose();
    }
}
