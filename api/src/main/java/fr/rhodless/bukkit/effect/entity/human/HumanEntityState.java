package fr.rhodless.bukkit.effect.entity.human;

import java.util.Collection;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public enum HumanEntityState {
    ON_FIRE((byte) 1),
    CROUCHED((byte) 2),
    INVISIBLE((byte) 32);

    private final byte byteValue;

    HumanEntityState(byte byteValue) {
        this.byteValue = byteValue;
    }

    public byte getByte() {
        return byteValue;
    }

    public static byte getMasked(HumanEntityState... states) {
        byte mask = 0;
        for (HumanEntityState state : states) {
            mask |= state.getByte();
        }
        return mask;
    }

    public static byte getMasked(Collection<HumanEntityState> states) {
        byte mask = 0;
        for (HumanEntityState state : states) {
            mask |= state.getByte();
        }
        return mask;
    }
}
