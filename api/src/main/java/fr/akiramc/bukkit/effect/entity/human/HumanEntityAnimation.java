package fr.akiramc.bukkit.effect.entity.human;

/**
 * Represents a human entity animation.
 */
public enum HumanEntityAnimation {
    /**
     * The main hand swing animation.
     */
    SWING_MAIN_HAND(0),
    /**
     * The take damage animation.
     */
    TAKE_DAMAGE(1),
    /**
     * The leave bed animation.
     */
    LEAVE_BED(1),
    /**
     * The off hand swing animation.
     */
    SWING_OFF_HAND(3),
    /**
     * The critical damage animation.
     */
    CRITICAL_DAMAGE(4),
    /**
     * The magical damage animation.
     */
    MAGICAL_DAMAGE(5);

    private final int id;

    /**
     * Creates a new human entity animation.
     *
     * @param id The animation id.
     */
    HumanEntityAnimation(int id) {
        this.id = id;
    }

    /**
     * Gets the animation id.
     *
     * @return The animation id.
     */
    public int getId() {
        return id;
    }
}
