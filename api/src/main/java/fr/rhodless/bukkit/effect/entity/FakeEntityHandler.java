package fr.rhodless.bukkit.effect.entity;

import fr.rhodless.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.rhodless.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.rhodless.bukkit.effect.entity.defaults.HologramFakeEntity;
import fr.rhodless.bukkit.effect.entity.defaults.HumanFakeEntity;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface FakeEntityHandler {

    FakeEntity spawnEntity(FakeEntityWrapper entityHandler, Location at);

    BukkitFakeEntity spawnBukkitEntity(EntityType entityType, Location at);

    HologramFakeEntity spawnHologram(Location at, String text);

    HumanFakeEntity spawnHumanEntity(Location at);
}
