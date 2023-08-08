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
public enum BarStyle {

    SOLID(0),
    SEGMENTED_6(1),
    SEGMENTED_10(2),
    SEGMENTED_12(3),
    SEGMENTED_20(4);

    private final int id;

    @ConstructorProperties({"id"})
    BarStyle(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}

