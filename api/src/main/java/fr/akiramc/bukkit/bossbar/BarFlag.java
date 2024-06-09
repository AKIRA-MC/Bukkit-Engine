package fr.akiramc.bukkit.bossbar;

import java.beans.ConstructorProperties;

/**
 * Represents the flags of a {@link BossBar}.
 */
public enum BarFlag {
    /**
     * Makes the boss bar dark.
     */
    DARKEN_SKY(1),
    /**
     * Plays the boss music.
     */
    PLAY_BOSS_MUSIC(2);

    private final int id;

    @ConstructorProperties({"id"})
    BarFlag(int id) {
        this.id = id;
    }

    /**
     * Returns the id of the flag.
     *
     * @return The ID of the flag.
     */
    public int getId() {
        return id;
    }
}
