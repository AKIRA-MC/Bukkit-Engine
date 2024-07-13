package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a text attribute of a picture entity.
 */
public class TextAttribute extends Attribute {
    private final List<TextItem> textItems = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Creates a new text attribute.
     *
     * @param x The x position for alignment.
     * @param y The y position for alignment.
     */
    public TextAttribute(int x, int y) {
        super(x, y);
        this.x = x;
        this.y = y;
    }

    /**
     * Adds a text item to the attribute.
     *
     * @param text         The text to display.
     * @param color        The color of the text.
     * @param size         The size of the text.
     * @param name         The name of the font.
     * @param style        The style of the text.
     * @param fontFile     The file of the font (can be null).
     * @param outlineColor The outline color of the text (can be null).
     * @return The text attribute.
     */
    public TextAttribute addTextItem(String text, Color color, int size, String name, int style, File fontFile, Color outlineColor) {
        textItems.add(new TextItem(text, color, size, name, style, fontFile, outlineColor));
        return this;
    }

    /**
     * Adds a text item to the attribute.
     *
     * @param text         The text to display.
     * @param color        The color of the text.
     * @param size         The size of the text.
     * @param style        The style of the text.
     * @param outlineColor The outline color of the text (can be null).
     * @return The text attribute.
     */
    public TextAttribute addTextItem(String text, Color color, int size, int style, Color outlineColor) {
        textItems.add(new TextItem(text, color, size, style, outlineColor));
        return this;
    }

    /**
     * Adds a text item to the attribute.
     *
     * @param text         The text to display.
     * @param color        The color of the text.
     * @param size         The size of the text.
     * @param style        The style of the text.
     * @param maxLineWidth The maximum line width.
     * @param outlineColor The outline color of the text (can be null).
     * @return The text attribute.
     */
    public TextAttribute addTextItem(String text, Color color, int size, int style, int maxLineWidth, Color outlineColor) {
        textItems.add(new TextItem(text, color, size, style, maxLineWidth, outlineColor));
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
        return false;
    }

    /**
     * Applies the attribute to an image.
     *
     * @param image The image to apply the attribute to.
     */
    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        int xOffset = x;

        for (TextItem item : textItems) {
            Font font = new Font(item.name, item.style, item.size);

            if (item.fontFile != null) {
                try {
                    font = Font.createFont(Font.TRUETYPE_FONT, item.fontFile);
                    font = font.deriveFont(item.style, item.size);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            String text = item.text;
            int stringWidth = graphics.getFontMetrics(font).stringWidth(text);
            while (item.maxLineWidth != -1 && stringWidth > item.maxLineWidth) {
                text = text.substring(0, text.length() - 1);
                stringWidth = graphics.getFontMetrics(font).stringWidth(text);
            }

            graphics.setFont(font);

            if (item.outlineColor != null) {
                graphics.setColor(item.outlineColor);
                graphics.drawString(text, xOffset - 1, y - 1);
                graphics.drawString(text, xOffset - 1, y + 1);
                graphics.drawString(text, xOffset + 1, y - 1);
                graphics.drawString(text, xOffset + 1, y + 1);
            }

            graphics.setColor(item.color);
            graphics.drawString(text, xOffset, y);
            xOffset += graphics.getFontMetrics().stringWidth(text);
        }

        graphics.dispose();
    }

    public static class TextItem {
        private final String text;
        private final Color color;
        private final int size;
        private final String name;
        private final int style;
        private final File fontFile;
        private final int maxLineWidth;
        private final Color outlineColor;

        public TextItem(String text, Color color, int size, String name, int style, File fontFile, Color outlineColor) {
            this.text = text;
            this.color = color;
            this.size = size;
            this.name = name;
            this.style = style;
            this.fontFile = fontFile;
            this.maxLineWidth = -1;
            this.outlineColor = outlineColor;
        }

        public TextItem(String text, Color color, int size, int style, Color outlineColor) {
            this.text = text;
            this.color = color;
            this.size = size;
            this.style = style;
            this.name = "Arial";
            this.fontFile = null;
            this.maxLineWidth = -1;
            this.outlineColor = outlineColor;
        }

        public TextItem(String text, Color color, int size, int style, int maxLineWidth, Color outlineColor) {
            this.text = text;
            this.color = color;
            this.size = size;
            this.style = style;
            this.name = "Arial";
            this.fontFile = null;
            this.maxLineWidth = maxLineWidth;
            this.outlineColor = outlineColor;
        }
    }
}