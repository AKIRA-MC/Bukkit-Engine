package fr.rhodless.bukkit.bossbar;

import java.beans.ConstructorProperties;

public enum BarColor {

    PINK(0),
    BLUE(1),
    RED(2),
    GREEN(3),
    YELLOW(4),
    PURPLE(5),
    WHITE(6);

    private final int id;

    @ConstructorProperties({"id"})
    BarColor(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
