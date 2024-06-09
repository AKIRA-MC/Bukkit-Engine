package fr.akiramc.bukkit.scheduler.list;

import fr.akiramc.bukkit.scheduler.AbstractScheduler;
import fr.akiramc.bukkit.scheduler.Scheduler;

import java.util.function.Supplier;

/**
 * A supplier scheduler is a scheduler that will run until the supplier returns true.
 */
public class SupplierScheduler extends AbstractScheduler {
    private final Supplier<Boolean> canceler;
    private final Runnable onFinish;

    /**
     * @param canceler The supplier that will be checked every tick to see if the scheduler should stop.
     */
    public SupplierScheduler(Supplier<Boolean> canceler) {
        this.canceler = canceler;
        this.onFinish = null;
    }

    /**
     * @param canceler The supplier that will be checked every tick to see if the scheduler should stop.
     * @param onFinish The runnable that will be executed when the scheduler stops.
     */
    public SupplierScheduler(Supplier<Boolean> canceler, Runnable onFinish) {
        this.canceler = canceler;
        this.onFinish = onFinish;
    }

    /**
     * @return The supplier that will be checked every tick to see if the scheduler should stop.
     */
    public Supplier<Boolean> getCanceller() {
        return canceler;
    }

    /**
     * Returns true if the scheduler should continue, false otherwise.
     *
     * @param scheduler The scheduler that is running the task.
     * @return True if the scheduler should continue, false otherwise.
     */
    @Override
    public boolean onTick(Scheduler scheduler) {
        if (this.canceler.get()) {
            if (this.onFinish != null) {
                this.onFinish.run();
            }
            return false;
        }

        return true;
    }
}
