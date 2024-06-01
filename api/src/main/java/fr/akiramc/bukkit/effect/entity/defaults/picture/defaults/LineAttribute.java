package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import java.awt.*;
import java.awt.image.BufferedImage;

public class LineAttribute extends Attribute {
    private final int x2;
    private final int y2;
    private Color color = Color.BLACK;

    public LineAttribute(int x1, int y1, int x2, int y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
    }

    public LineAttribute color(Color color) {
        this.color = color;
        return this;
    }

    @Override
    public boolean isInteractable(int x, int y) {
        return x >= this.x && x <= this.x2 && y >= this.y && y <= this.y2;
    }

    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        graphics.drawLine(x, y, x2, y2);
        graphics.dispose();
    }
}
