package fr.akiramc.bukkit.scheduler;

import fr.akiramc.bukkit.BukkitAPI;

/**
 * This is the default runnable for the scheduler.
 */
public interface ActionRunnable extends Runnable {
    /**
     * This method cancels the scheduler.
     */
    default void cancel() {
        BukkitAPI.getSchedulerHandler().cancelTask(this);
    }
}
