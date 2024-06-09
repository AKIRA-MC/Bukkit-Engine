package fr.akiramc.bukkit.scheduler;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scheduler.list.SupplierScheduler;
import fr.akiramc.bukkit.scheduler.list.TimeScheduler;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * This is the scheduler interface.
 */
public interface Scheduler {
    /**
     * This method runs the scheduler.
     */
    void run();

    /**
     * This method cancels the scheduler.
     */
    void cancel();

    /**
     * This method returns the number of ticks that have passed since the scheduler started.
     *
     * @return The number of ticks that have passed since the scheduler started.
     */
    long getTicks();

    /**
     * This builder class is used to create a new scheduler easily.
     */
    class Builder {
        private final List<AbstractScheduler> schedulers = new ArrayList<>();
        private SchedulerType type;
        private ActionRunnable runnable;
        private long period = 0;
        private long time = 0;

        /**
         * This method sets the scheduler type to TIMER and sets the period and time of the scheduler.
         *
         * @param period The period of the scheduler.
         * @param time   The amount of time that the scheduler should run for.
         * @return The builder.
         */
        public Builder asTimerTask(long period, long time) {
            this.type = SchedulerType.TIMER;
            this.period = period;
            this.time = time;

            return this;
        }

        /**
         * This method sets the scheduler type to timer and sets the time of the scheduler.
         *
         * @param time The amount of time that the scheduler should run for.
         * @return The builder.
         */
        public Builder asTimerTask(long time) {
            return asTimerTask(0, time);
        }

        /**
         * This method sets the scheduler type to LATER and sets the time of the scheduler.
         *
         * @param time The amount of time that the scheduler should run for.
         * @return The builder.
         */
        public Builder asLaterTask(long time) {
            this.type = SchedulerType.LATER;
            this.time = time;

            return this;
        }

        /**
         * This method sets the runnable that will be executed by the scheduler.
         *
         * @param runnable The runnable that will be executed by the scheduler.
         * @return The builder.
         */
        public Builder asTask(ActionRunnable runnable) {
            this.runnable = runnable;

            return this;
        }

        /**
         * This method adds a timer canceller scheduler to the scheduler.
         *
         * @param time     The amount of time that the scheduler should run for.
         * @param runnable The runnable that will be executed by the scheduler.
         * @return The builder.
         */
        public Builder addTimerCanceller(long time, Runnable runnable) {
            this.schedulers.add(new TimeScheduler(time, runnable));

            return this;
        }

        /**
         * This method adds a timer canceller scheduler to the scheduler.
         *
         * @param time The amount of time that the scheduler should run for.
         * @return The builder.
         */
        public Builder addTimerCanceller(long time) {
            this.schedulers.add(new TimeScheduler(time));

            return this;
        }

        /**
         * This method adds a supplier canceller scheduler to the scheduler.
         *
         * @param supplier The supplier that will be checked every tick to see if the scheduler should stop.
         * @param runnable The runnable that will be executed when the scheduler stops.
         * @return The builder.
         */
        public Builder addSupplierCanceller(Supplier<Boolean> supplier, Runnable runnable) {
            this.schedulers.add(new SupplierScheduler(supplier, runnable));

            return this;
        }

        /**
         * This method adds a supplier canceller scheduler to the scheduler.
         *
         * @param supplier The supplier that will be checked every tick to see if the scheduler should stop.
         * @return The builder.
         */
        public Builder addSupplierCanceller(Supplier<Boolean> supplier) {
            this.schedulers.add(new SupplierScheduler(supplier));

            return this;
        }

        /**
         * This method runs the scheduler.
         *
         * @return The scheduler.
         */
        public Scheduler run() {
            Validate.notNull(type, "Type cannot be null");

            if (this.runnable == null) {
                this.runnable = () -> {
                };
            }

            return switch (type) {
                case TIMER -> BukkitAPI.getSchedulerHandler().runTaskTimer(runnable, period, time, schedulers.toArray(new AbstractScheduler[0]));
                case LATER -> BukkitAPI.getSchedulerHandler().runTaskLater(runnable, time);
            };
        }
    }
}
