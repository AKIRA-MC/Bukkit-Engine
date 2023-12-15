package fr.akiramc.bukkit.scheduler;

import fr.akiramc.bukkit.BukkitAPI;

public interface ActionRunnable extends Runnable {
    default void cancel() {
        BukkitAPI.getSchedulerHandler().cancelTask(this);
    }
}
