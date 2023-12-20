package fr.akiramc.bukkit.menu.bukkit;

import fr.akiramc.bukkit.menu.EngineMenuHandler;
import fr.akiramc.bukkit.menu.Menu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * This Project is the property of Refine Development © 2021
 * Redistribution of this Project is not allowed
 *
 * @author Drizzy
 * Created at 4/15/2021
 * Project: Phoenix
 */

@RequiredArgsConstructor
public class MenuUpdateTask implements Runnable {
    private final EngineMenuHandler handler;

    /**
     * Basically update the menu's contents periodically
     */
    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Menu menu = handler.getByPlayer(player);
            if (menu == null)
                continue;

            if (menu.isAutoUpdate()) {
                menu.setOpenedByMenu(true);
                handler.openMenu(menu, player);
            }
        }
    }
}