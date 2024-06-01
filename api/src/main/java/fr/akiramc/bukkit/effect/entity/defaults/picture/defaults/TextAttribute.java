package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import com.google.common.collect.Table;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import org.bukkit.entity.Player;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class TextAttribute extends Attribute {

    private String text = "";
    private Color color = Color.BLACK;
    private int size = 12;

    private String name = "Arial";
    private int style = Font.PLAIN;

    private File fontFile;

    public TextAttribute(int x, int y) {
        super(x, y);
    }

    public TextAttribute text(String text) {
        this.text = text;
        return this;
    }

    public TextAttribute size(int size) {
        this.size = size;
        return this;
    }

    public TextAttribute color(Color color) {
        this.color = color;
        return this;
    }

    public TextAttribute style(int style) {
        this.style = style;
        return this;
    }

    public TextAttribute name(String name) {
        this.name = name;
        return this;
    }

    public TextAttribute name(File file){
        if (!file.getName().endsWith(".ttg")) {
            return this;
        }

        this.fontFile = file;
        return this;
    }

    @Override
    public boolean isInteractable(int x, int y) {
        return false;
    }

    @Override
    public void apply(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();

        Font font = new Font(name, style, size);

        if(fontFile != null){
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
