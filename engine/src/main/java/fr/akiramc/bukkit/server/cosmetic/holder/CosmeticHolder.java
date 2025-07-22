package fr.akiramc.bukkit.server.cosmetic.holder;

import org.bukkit.Location;

public interface CosmeticHolder {

    Location getLocation();
    Location getEyeLocation();

    int getEntityId();

}
