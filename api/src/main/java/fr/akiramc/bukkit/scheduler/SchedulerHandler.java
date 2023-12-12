package fr.akiramc.bukkit.scheduler;

public interface SchedulerHandler {
    Scheduler runTaskTimer(ActionRunnable runnable, long period, long time, AbstractScheduler... schedulers);

    Scheduler runTaskTimer(ActionRunnable runnable, long time, AbstractScheduler... schedulers);

    Scheduler runTaskLater(ActionRunnable runnable, long time);

    void cancelTask(ActionRunnable runnable);
}
