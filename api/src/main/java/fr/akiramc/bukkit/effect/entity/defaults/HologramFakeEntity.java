package fr.akiramc.bukkit.effect.entity.defaults;

import fr.akiramc.bukkit.effect.entity.FakeEntity;

/**
 * Represents a hologram fake entity.
 */
public interface HologramFakeEntity extends FakeEntity {
    /**
     * Returns the text of the hologram.
     *
     * @return The text of the hologram.
     */
    String getText();

    /**
     * Sets the text of the hologram.
     *
     * @param text The text to set.
     */
    void setText(String text);
}
