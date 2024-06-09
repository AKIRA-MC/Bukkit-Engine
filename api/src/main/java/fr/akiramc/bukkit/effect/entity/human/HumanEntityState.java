package fr.akiramc.bukkit.effect.entity.human;

import java.util.Collection;

/**
 * Represents a human entity state.
 */
public enum HumanEntityState {
    /**
     * Represents a human entity that is on fire.
     */
    ON_FIRE((byte) 1),
    /**
     * Represents a human entity that is crouched.
     */
    CROUCHED((byte) 2),
    /**
     * Represents a human entity that is sprinting.
     */
    INVISIBLE((byte) 32);

    private final byte byteValue;

    /**
     * @param byteValue The byte value of the state.
     */
    HumanEntityState(byte byteValue) {
        this.byteValue = byteValue;
    }

    /**
     * Gets the mask of the states.
     *
     * @param states The states to get the mask for.
     * @return The mask of the states.
     */
    public static byte getMasked(HumanEntityState... states) {
        byte mask = 0;
        for (HumanEntityState state : states) {
            mask |= state.getByte();
        }
        return mask;
    }

    /**
     * Gets the mask of the states.
     *
     * @param states The states to get the mask for.
     * @return The mask of the states.
     */
    public static byte getMasked(Collection<HumanEntityState> states) {
        byte mask = 0;
        for (HumanEntityState state : states) {
            mask |= state.getByte();
        }
        return mask;
    }

    /**
     * Checks if the state is present in the mask.
     *
     * @return The byte value of the state.
     */
    public byte getByte() {
        return byteValue;
    }
}
