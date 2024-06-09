package fr.akiramc.bukkit.effect.entity;

/**
 * Represents the properties of a fake entity tracker.
 */
public interface FakeEntityTrackerProperties {
    /**
     * Get the visibility ticks of the fake entity.
     *
     * @return The visibility ticks of the fake entity.
     */
    int getVisibilityTicks();

    /**
     * Set the visibility ticks of the fake entity.
     *
     * @param visibilityTicks The visibility ticks of the fake entity.
     */
    void setVisibilityTicks(int visibilityTicks);

    /**
     * Get the view distance of the fake entity.
     *
     * @return The view distance of the fake entity.
     */
    int getViewDistance();

    /**
     * Set the view distance of the fake entity.
     *
     * @param viewDistance The view distance of the fake entity.
     */
    void setViewDistance(int viewDistance);
}
