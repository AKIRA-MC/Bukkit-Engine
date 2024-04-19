package fr.akiramc.bukkit.actionbar;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.nms.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionBarTask extends BukkitRunnable {
    private final BukkitEngine bukkitEngine;
    private final ActionBarHandler actionBarHandler;

    public ActionBarTask(BukkitEngine bukkitEngine, ActionBarHandler actionBarHandler) {
        this.bukkitEngine = bukkitEngine;
        this.actionBarHandler = actionBarHandler;

        this.runTaskTimer(bukkitEngine, 0, 2);
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.checkActionBar(player);
        }
    }

    private void checkActionBar(Player player) {
        String finalRender = actionBarHandler.getFinalRender(player);
        if (!finalRender.isEmpty()) {
            Title.sendActionBar(player, finalRender);
        }
    }
}