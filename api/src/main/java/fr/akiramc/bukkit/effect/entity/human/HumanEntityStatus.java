package fr.akiramc.bukkit.effect.entity.human;

/**
 * Represents the human entity status.
 */
public enum HumanEntityStatus {
    /**
     * The entity is hurt.
     */
    HURT(2),
    /**
     * The entity is dead.
     */
    DIE(3);

    private final int id;

    /**
     * @param id The id of the status.
     */
    HumanEntityStatus(int id) {
        this.id = id;
    }

    /**
     * Gets the id of the status.
     *
     * @return The id of the status.
     */
    public int getId() {
        return id;
    }
}
