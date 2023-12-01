package fr.akiramc.bukkit.menu;

import org.bukkit.entity.Player;

import java.rmi.server.UID;
import java.util.Map;
import java.util.UUID;

public interface MenuHandler {
    void openMenu(Player player, Menu menu);

    Menu getByPlayer(UUID player);

    Map<UUID, Menu> getOpenedMenus();
}
