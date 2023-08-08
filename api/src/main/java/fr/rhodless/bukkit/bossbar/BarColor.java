package fr.rhodless.bukkit.bossbar;

import java.beans.ConstructorProperties;

/*
 * This file is part of UHC.
 *
 * Copyright © 2022, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
