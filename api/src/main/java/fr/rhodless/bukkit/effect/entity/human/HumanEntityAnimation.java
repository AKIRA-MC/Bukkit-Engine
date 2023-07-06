package fr.rhodless.bukkit.effect.entity.human;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public enum HumanEntityAnimation {

    SWING_MAIN_HAND(0),
    TAKE_DAMAGE(1),
    LEAVE_BED(1),
    SWING_OFF_HAND(3),
    CRITICAL_DAMAGE(4),
    MAGICAL_DAMAGE(5);

    private final int id;

    HumanEntityAnimation(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
