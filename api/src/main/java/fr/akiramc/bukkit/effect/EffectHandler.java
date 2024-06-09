package fr.akiramc.bukkit.effect;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;

/**
 * This interface is used to get the FakeEntityHandler.
 *
 * @see BukkitAPI#getEffectHandler()
 */
public interface EffectHandler {
    FakeEntityHandler getFakeEntityHandler();
}
