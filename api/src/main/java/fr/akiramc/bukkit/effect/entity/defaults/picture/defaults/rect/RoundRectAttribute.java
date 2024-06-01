package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RoundRectAttribute extends RectAttribute {
    private int arcWidth = 10;
    private int arcHeight = 10;

    public RoundRectAttribute(int x1, int y1, int x2, int y2) {
        super(x1, y1, x2, y2);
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
            return x >= this.x && x <= this.x + getX2() && y >= this.y && y <= this.y + getY2();
        }

        return x >= this.x && x <= this.x + getX2() && (y == this.y || y == this.y + getY2())
                || y >= this.y && y <= this.y + getY2() && (x == this.x || x == this.x + getX2());
    }

    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        if (type == RectType.FILLED) {
            graphics.fillRoundRect(x, y, getX2(), getX2(), arcWidth, arcHeight);
        } else {
            graphics.drawRoundRect(x, y, getX2(), getY2(), arcWidth, arcHeight);
        }
        graphics.dispose();
    }
}
