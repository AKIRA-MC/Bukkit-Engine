package fr.akiramc.bukkit.scheduler;

import fr.akiramc.bukkit.BukkitEngine;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.List;

@Getter
public class EngineScheduler implements Scheduler {
    private final BukkitEngine bukkitEngine;

    private final ActionRunnable runnable;
    private final List<AbstractScheduler> schedulers;
    private final SchedulerType schedulerType;

    private final long period;
    private final long time;

    private long ticks;

    public EngineScheduler(BukkitEngine bukkitEngine, ActionRunnable runnable, List<AbstractScheduler> schedulers, SchedulerType schedulerType,
                           long period, long time) {
        this.bukkitEngine = bukkitEngine;
        this.runnable = runnable;
        this.schedulers = schedulers;
        this.schedulerType = schedulerType;
        this.period = period;
        this.time = time;
    }

    @Override
    public void run() {
        boolean shouldStop = false;

        if (!(this.schedulerType == SchedulerType.TIMER && this.ticks < this.period)) {
            for (AbstractScheduler scheduler : this.schedulers) {
                if (!scheduler.onTick(this)) {
                    shouldStop = true;
                    break;
                }
            }
        }

        if (shouldStop) {
            this.cancel();
            return;
        }

        if (this.schedulerType == SchedulerType.LATER && this.ticks == this.time) {
            this.runRunnable();
            this.cancel();
            return;
        }

        if (this.schedulerType == SchedulerType.TIMER && this.ticks >= this.period
                && (this.ticks - this.period) % this.time == 0) {
            this.runRunnable();
        }

        this.ticks++;
    }

    @Override
    public void cancel() {
        Bukkit.getScheduler().runTask(bukkitEngine, () ->
                bukkitEngine.getSchedulerHandler().getSchedulers().remove(this));
    }

    @Override
    public long getTicks() {
        return ticks;
    }

    private void runRunnable() {
        try {
            this.runnable.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
