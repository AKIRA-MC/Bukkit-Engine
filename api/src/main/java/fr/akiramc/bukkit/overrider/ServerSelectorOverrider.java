package fr.akiramc.bukkit.overrider;

import fr.akiramc.bukkit.menu.Button;

/**
 * This interface is used to override the default server selector.
 */
public interface ServerSelectorOverrider {
    /**
     * Get the button to open the center button
     *
     * @return The button to open the center button
     */
    Button getTeleportToSpawnButton();

    /**
     * Get the button to open the parkour menu
     *
     * @return The button to open the parkour menu.
     */
    Button getParkourButton();
}
