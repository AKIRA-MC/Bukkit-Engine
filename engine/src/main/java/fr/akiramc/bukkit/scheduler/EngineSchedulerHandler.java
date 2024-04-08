package fr.akiramc.bukkit.scheduler;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.scheduler.task.SchedulerTask;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;

@Getter
public class EngineSchedulerHandler implements SchedulerHandler {
    private final BukkitEngine bukkitEngine;

    private final SchedulerTask schedulerTask;
    private final Set<EngineScheduler> schedulers = Sets.newConcurrentHashSet();

    public EngineSchedulerHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
        this.schedulerTask = new SchedulerTask(this);
    }

    @Override
    public Scheduler runTaskTimer(ActionRunnable runnable, long period, long time, AbstractScheduler... schedulers) {
        EngineScheduler scheduler = new EngineScheduler(bukkitEngine, runnable, Arrays.asList(schedulers), SchedulerType.TIMER, period, time);

        this.schedulers.add(scheduler);

        return scheduler;
    }

    @Override
    public Scheduler runTaskTimer(ActionRunnable runnable, long time, AbstractScheduler... schedulers) {
        return this.runTaskTimer(runnable, 0, time, schedulers);
    }

    @Override
    public Scheduler runTaskLater(ActionRunnable runnable, long time) {
        EngineScheduler scheduler = new EngineScheduler(bukkitEngine, runnable, new ArrayList<>(), SchedulerType.LATER, 0, time);

        this.schedulers.add(scheduler);

        return scheduler;
    }

    @Override
    public void cancelTask(ActionRunnable runnable) {
        this.schedulers.removeIf(scheduler -> scheduler.getRunnable().equals(runnable));
    }
}
