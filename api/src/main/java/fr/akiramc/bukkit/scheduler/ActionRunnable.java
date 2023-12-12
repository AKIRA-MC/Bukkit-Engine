package fr.akiramc.bukkit.scheduler;

import fr.akiramc.bukkit.BukkitAPI;

public abstract class ActionRunnable implements Runnable {
    public final void cancel() {
        BukkitAPI.getSchedulerHandler().cancelTask(this);
    }
}
