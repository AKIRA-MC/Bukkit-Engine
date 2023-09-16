package fr.akiramc.bukkit.effect;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntityHandler;
import lombok.Getter;

@Getter
public class EngineEffectHandler implements EffectHandler {
    private final BukkitEngine bukkitEngine;

    private final EngineFakeEntityHandler fakeEntityHandler;

    public EngineEffectHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
        this.fakeEntityHandler = new EngineFakeEntityHandler(bukkitEngine);
    }
}
