package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RoundRectAttribute extends RectAttribute {
    private int arcWidth = 10;
    private int arcHeight = 10;

    public RoundRectAttribute(int x1, int y1, int width, int height) {
        super(x1, y1, width, height);
    }

    public RoundRectAttribute arcWidth(int arcWidth) {
        this.arcWidth = arcWidth;
        return this;
    }

    public RoundRectAttribute arcHeight(int arcHeight) {
        this.arcHeight = arcHeight;
        return this;
    }

    @Override
    public boolean isInteractable(int x, int y) {
        if (type == RectType.FILLED) {
            return x >= this.x && x <= this.x + width && y >= this.y && y <= this.y + height;
        }

        return x >= this.x && x <= this.x + width && (y == this.y || y == this.y + height)
                || y >= this.y && y <= this.y + height && (x == this.x || x == this.x + width);
    }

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
