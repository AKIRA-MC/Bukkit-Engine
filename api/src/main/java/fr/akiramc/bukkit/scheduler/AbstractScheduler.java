package fr.akiramc.bukkit.scheduler;

/**
 * This is the abstract class that all custom schedulers must extend.
 */
public abstract class AbstractScheduler {
    /**
     * This method is called every tick by the scheduler.
     *
     * @param scheduler The scheduler that is running the task.
     * @return True if the scheduler should continue, false otherwise.
     */
    public abstract boolean onTick(Scheduler scheduler);
}
