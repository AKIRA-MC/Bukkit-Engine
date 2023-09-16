package fr.akiramc.bukkit.nametag;

import org.bukkit.entity.Player;

public class NametagThread extends Thread {

    private final EngineNametagHandler engineNameTagHandler;

    /**
     * Nametag Thread.
     *
     * @param engineNameTagHandler instance.
     */
    public NametagThread(EngineNametagHandler engineNameTagHandler) {
        this.engineNameTagHandler = engineNameTagHandler;
        this.start();
    }

    @Override
    public void run() {
        while (true) {
            try {
                this.tick();
                sleep(50 * engineNameTagHandler.getTicks());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Thread Tick Logic.
     */
    private void tick() {
        if (this.engineNameTagHandler.getAdapter() == null) {
            return;
        }

        for (Player player : this.engineNameTagHandler.getBukkitEngine().getServer().getOnlinePlayers()) {
            NametagBoard board = this.engineNameTagHandler.getBoards().get(player.getUniqueId());

            // This shouldn't happen, but just in case.
            if (board != null) {
                board.update();
            }
        }
    }

}
