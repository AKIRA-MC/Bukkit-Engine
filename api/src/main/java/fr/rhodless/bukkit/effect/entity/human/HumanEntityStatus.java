package fr.rhodless.bukkit.effect.entity.human;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public enum HumanEntityStatus {
    HURT(2),
    DIE(3);

    private final int id;

    HumanEntityStatus(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
