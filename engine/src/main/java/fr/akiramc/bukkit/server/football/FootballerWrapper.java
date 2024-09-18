package fr.akiramc.bukkit.server.football;

import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.Cuboid;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public interface FootballerWrapper {
    World getWorld();

    Cuboid getRedGoal();

    Cuboid getBlueGoal();

    Location getCornerFieldA();

    Location getCornerFieldB();

    Location getCenterLocation();

    Location getStatsLocation();

    boolean isValid(Player player, BukkitPlayer bukkitPlayer);

    void updateInventory(boolean inFootball, Player player);
}
