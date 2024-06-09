package fr.akiramc.bukkit.bossbar;

import java.beans.ConstructorProperties;

/**
 * Represents the flags of a {@link BossBar}.
 */
public enum BarStyle {
    /**
     * A solid bar.
     */
    SOLID(0),
    /**
     * A segmented bar.
     */
    SEGMENTED_6(1),
    /**
     * A segmented bar.
     */
    SEGMENTED_10(2),
    /**
     * A segmented bar.
     */
    SEGMENTED_12(3),
    /**
     * A segmented bar.
     */
    SEGMENTED_20(4);

    private final int id;

    @ConstructorProperties({"id"})
    BarStyle(int id) {
        this.id = id;
    }

    /**
     * Returns the id of the style.
     *
     * @return The ID of the style.
     */
    public int getId() {
        return id;
    }
}

