package fr.rhodless.bukkit.bossbar;

import java.beans.ConstructorProperties;

public enum BarFlag {

    DARKEN_SKY(1),
    PLAY_BOSS_MUSIC(2);

    private final int id;

    @ConstructorProperties({"id"})
    BarFlag(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
