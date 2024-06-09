package fr.akiramc.bukkit.scheduler;

/**
 * This is the default runnable for the scheduler.
 */
public interface SchedulerHandler {
    /**
     * This method runs a task repeatedly after a certain period of time.
     *
     * @param runnable   The runnable that will be executed.
     * @param period     The period of the scheduler.
     * @param time       The amount of time that the scheduler should run for.
     * @param schedulers The schedulers that will be executed.
     * @return The scheduler.
     */
    Scheduler runTaskTimer(ActionRunnable runnable, long period, long time, AbstractScheduler... schedulers);

    /**
     * This method runs a task repeatedly after a certain period of time.
     *
     * @param runnable   The runnable that will be executed.
     * @param time       The amount of time that the scheduler should run for.
     * @param schedulers The schedulers that will be executed.
     * @return The scheduler.
     */
    Scheduler runTaskTimer(ActionRunnable runnable, long time, AbstractScheduler... schedulers);

    /**
     * This method runs a task after a certain amount of time.
     *
     * @param runnable The runnable that will be executed.
     * @param time     The amount of time that the scheduler should run for.
     * @return The scheduler.
     */
    Scheduler runTaskLater(ActionRunnable runnable, long time);

    /**
     * This method cancels a task.
     *
     * @param runnable The runnable that will be executed.
     */
    void cancelTask(ActionRunnable runnable);
}
