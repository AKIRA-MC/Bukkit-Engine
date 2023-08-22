package fr.rhodless.bukkit.effect;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.effect.entity.EngineFakeEntityHandler;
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
