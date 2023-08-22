package fr.rhodless.bukkit.scheduler;

import org.bukkit.scheduler.BukkitRunnable;

public class SchedulerTask extends BukkitRunnable {
    private final EngineSchedulerHandler schedulerHandler;

    public SchedulerTask(EngineSchedulerHandler schedulerHandler) {
        this.schedulerHandler = schedulerHandler;

        this.runTaskTimer(schedulerHandler.getBukkitEngine().getPlugin(), 0, 1);
    }

    @Override
    public void run() {
        for (Scheduler scheduler : schedulerHandler.getSchedulers()) {
            try {
                scheduler.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
