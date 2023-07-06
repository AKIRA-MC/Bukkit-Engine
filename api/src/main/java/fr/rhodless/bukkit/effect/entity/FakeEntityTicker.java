package fr.rhodless.bukkit.effect.entity;

import org.bukkit.entity.Player;

import java.util.Collection;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface FakeEntityTicker {

    void onTick(FakeEntity entity, Collection<Player> viewers);
}
