package fr.akiramc.bukkit.bossbar;

import java.beans.ConstructorProperties;

/**
 * Represents the color of a {@link BossBar}.
 */
public enum BarColor {
    /**
     * Pink color.
     */
    PINK(0),
    /**
     * Blue color.
     */
    BLUE(1),
    /**
     * Red color.
     */
    RED(2),
    /**
     * Green color.
     */
    GREEN(3),
    /**
     * Yellow color.
     */
    YELLOW(4),
    /**
     * Purple color.
     */
    PURPLE(5),
    /**
     * White color.
     */
    WHITE(6);

    private final int id;

    @ConstructorProperties({"id"})
    BarColor(int id) {
        this.id = id;
    }

    /**
     * Returns the id of the color.
     *
     * @return The ID of the color.
     */
    public int getId() {
        return id;
    }
}
