package fr.akiramc.bukkit.overrider;

import fr.akiramc.shared.server.ServerData;
import org.bukkit.entity.Player;

public interface PrivateOverrider {
    boolean hasPermission(Player player);
}
