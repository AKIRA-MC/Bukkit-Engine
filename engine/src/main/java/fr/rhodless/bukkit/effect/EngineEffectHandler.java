package fr.rhodless.bukkit.effect;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.effect.entity.EngineFakeEntityHandler;
import lombok.Getter;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineEffectHandler implements EffectHandler {

    private final BukkitEngine plugin;

    private final EngineFakeEntityHandler fakeEntityManager;

    public EngineEffectHandler(BukkitEngine plugin) {
        this.plugin = plugin;
        this.fakeEntityManager = new EngineFakeEntityHandler(plugin);
    }
}
