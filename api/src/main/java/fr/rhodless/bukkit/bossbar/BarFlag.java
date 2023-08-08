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
