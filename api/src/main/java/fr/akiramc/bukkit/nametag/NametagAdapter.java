package fr.akiramc.bukkit.nametag;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * This interface is used to create a nametag adapter.
 */
public interface NametagAdapter {
    /**
     * This method is called every tick to get the nametag plate of
     * every player.
     *
     * @param player The player to get the nametag of.
     * @return The nametag of the player.
     */
    List<BufferedNametag> getPlate(Player player);

    /**
     * This method is called every tick to check if
     * the nametag of a player should display the health.
     * Value can be null if the nametag should not display the health.
     *
     * @param player The player to get the health view of.
     * @return The health view of the player.
     */
    HealthView showHealthBelowName(Player player);
}
