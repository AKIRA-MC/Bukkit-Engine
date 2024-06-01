package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect;

import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.Attribute;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RectAttribute extends Attribute {
    private final int x2;
    private final int y2;

    protected Color color = Color.BLACK;
    protected RectType type = RectType.OUTLINE;

    public RectAttribute(int x1, int y1, int x2, int y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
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
        if (type == RectType.FILLED) {
            return x >= this.x && x <= this.x + x2 && y >= this.y && y <= this.y + y2;
        }

        return x >= this.x && x <= this.x + x2 && (y == this.y || y == this.y + y2)
                || y >= this.y && y <= this.y + y2 && (x == this.x || x == this.x + x2);
    }

    public int getX2() {
        return x2;
    }

    public int getY2() {
        return y2;
    }

    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        if (type == RectType.FILLED) {
            graphics.fillRect(x, y, x2, y2);
        } else {
            graphics.drawRect(x, y, x2, y2);
        }
        graphics.dispose();
    }
}
