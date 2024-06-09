package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Represents a text attribute of a picture entity.
 */
public class TextAttribute extends Attribute {
    private String text = "";
    private Color color = Color.BLACK;
    private int size = 12;

    private String name = "Arial";
    private int style = Font.PLAIN;

    private File fontFile;

    /**
     * Creates a new text attribute.
     *
     * @param x The x position of the text.
     * @param y The y position of the text.
     */
    public TextAttribute(int x, int y) {
        super(x, y);
    }

    /**
     * Sets the text to display.
     *
     * @param text The text to display.
     * @return The text attribute.
     */
    public TextAttribute text(String text) {
        this.text = text;
        return this;
    }

    /**
     * Sets the size of the text.
     *
     * @param size The size of the text.
     * @return The text attribute.
     */
    public TextAttribute size(int size) {
        this.size = size;
        return this;
    }

    /**
     * Sets the color of the text.
     *
     * @param color The color of the text.
     * @return The text attribute.
     */
    public TextAttribute color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * Sets the style of the text.
     *
     * @param style The style of the text.
     * @return The text attribute.
     */
    public TextAttribute style(int style) {
        this.style = style;
        return this;
    }

    /**
     * Sets the name of the font.
     *
     * @param name The name of the font.
     * @return The text attribute.
     */
    public TextAttribute name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Sets the file of the font.
     *
     * @param file The file of the font.
     * @return The text attribute.
     */
    public TextAttribute name(File file) {
        if (!file.getName().endsWith(".ttg")) {
            return this;
        }

        this.fontFile = file;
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

        Font font = new Font(name, style, size);

        if (fontFile != null) {
            try {
                font = Font.createFont(Font.TRUETYPE_FONT, fontFile);
                font = font.deriveFont(style, size);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        graphics.setFont(font);
        graphics.setColor(color);
        graphics.drawString(text, x, y);
        graphics.dispose();
    }
}
