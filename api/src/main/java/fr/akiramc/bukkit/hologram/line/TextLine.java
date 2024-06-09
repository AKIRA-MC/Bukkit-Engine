package fr.akiramc.bukkit.hologram.line;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.defaults.HologramFakeEntity;
import fr.akiramc.bukkit.hologram.Hologram;
import org.bukkit.Location;

/**
 * Represents a line in a hologram that displays text.
 */
public class TextLine extends Line<HologramFakeEntity> {
    private String text;

    /**
     * Creates a new text line.
     *
     * @param text The text of the line
     */
    public TextLine(String text) {
        this.text = text;
    }

    /**
     * Create a new text line with an empty text.
     *
     * @param hologram The hologram.
     * @param location The location of the line.
     */
    @Override
    public void create(Hologram hologram, Location location) {
        fakeEntity = BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHologram(location, text);
        super.create(hologram, location);
    }

    /**
     * Remove the line.
     */
    @Override
    public void remove() {
        super.remove();
        text = null;
    }

    /**
     * Gets the text of the line.
     *
     * @return The text of the line.
     */
    public String getText() {
        return text;
    }

    /**
     * Sets the text of the line.
     *
     * @param text The text of the line.
     */
    public void setText(String text) {
        this.text = text;
        fakeEntity.setText(text);
    }
}
