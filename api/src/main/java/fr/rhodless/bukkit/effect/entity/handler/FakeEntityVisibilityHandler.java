package fr.rhodless.bukkit.effect.entity.handler;

import org.bukkit.entity.Player;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public abstract class FakeEntityVisibilityHandler {

    public abstract boolean isVisibleFor(Player otherPlayer);
}
