package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.Attribute;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RectAttribute extends Attribute {
    protected final int width;
    protected final int height;

    protected Color color = Color.BLACK;
    protected RectType type = RectType.OUTLINE;

    public RectAttribute(int x, int y, int width, int height) {
        super(x, y);
        this.width = Math.min(width, 128);
        this.height = Math.min(height, 128);
    }

    public RectAttribute color(Color color) {
        this.color = color;
        return this;
    }

    public RectAttribute type(RectType type) {
        this.type = type;
        return this;
    }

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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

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
