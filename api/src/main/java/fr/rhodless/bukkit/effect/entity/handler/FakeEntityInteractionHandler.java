package fr.rhodless.bukkit.effect.entity.handler;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public abstract class FakeEntityInteractionHandler {

    public abstract void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick);
}
