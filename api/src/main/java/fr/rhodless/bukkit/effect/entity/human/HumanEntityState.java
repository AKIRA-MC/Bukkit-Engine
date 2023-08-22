package fr.rhodless.bukkit.effect.entity.human;

import java.util.Collection;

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
