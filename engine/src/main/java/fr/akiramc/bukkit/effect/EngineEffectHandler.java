package fr.akiramc.bukkit.effect;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntityHandler;
import lombok.Getter;

@Getter
public class EngineEffectHandler implements EffectHandler {

    private final BukkitEngine plugin;

    private final EngineFakeEntityHandler fakeEntityHandler;

    public EngineEffectHandler(BukkitEngine plugin) {
        this.plugin = plugin;
        this.fakeEntityHandler = new EngineFakeEntityHandler(plugin);
    }
}
