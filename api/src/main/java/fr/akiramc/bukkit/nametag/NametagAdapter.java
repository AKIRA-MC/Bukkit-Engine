package fr.akiramc.bukkit.nametag;

import org.bukkit.entity.Player;

import java.util.List;

public interface NametagAdapter {
    List<BufferedNametag> getPlate(Player player);

    HealthView showHealthBelowName(Player player);
}
