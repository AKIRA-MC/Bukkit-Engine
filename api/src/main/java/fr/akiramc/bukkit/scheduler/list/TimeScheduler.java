package fr.akiramc.bukkit.scheduler.list;

import fr.akiramc.bukkit.scheduler.AbstractScheduler;
import fr.akiramc.bukkit.scheduler.Scheduler;

/**
 * A time scheduler is a scheduler that will run until a certain amount of time has passed.
 */
public class TimeScheduler extends AbstractScheduler {
    private final long time;
    private final Runnable onFinish;
    private long ticks = 0;

    /**
     * @param time The amount of time that the scheduler should run for.
     */
    public TimeScheduler(long time) {
        this.time = time;
        this.onFinish = null;
    }

    /**
     * @param time     The amount of time that the scheduler should run for.
     * @param onFinish The runnable that will be executed when the scheduler stops.
     */
    public TimeScheduler(long time, Runnable onFinish) {
        this.time = time;
        this.onFinish = onFinish;
    }

    /**
     * Returns the amount of time that the scheduler should run for.
     *
     * @return The amount of time that the scheduler should run for.
     */
    public long getTime() {
        return time;
    }

    /**
     * Returns true if the scheduler should continue, false otherwise.
     *
     * @param scheduler The scheduler that is running the task.
     * @return True if the scheduler should continue, false otherwise.
     */
    @Override
    public boolean onTick(Scheduler scheduler) {
        if (ticks++ == time) {
            if (this.onFinish != null) {
                this.onFinish.run();
            }
            return false;
        }

        return true;
    }
}
