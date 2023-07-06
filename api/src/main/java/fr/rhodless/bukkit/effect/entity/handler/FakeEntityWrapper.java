package fr.rhodless.bukkit.effect.entity.handler;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.Location;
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
public abstract class FakeEntityWrapper {

    public abstract void onShow(FakeEntity entity, Collection<Player> viewers);

    public abstract void onHide(FakeEntity entity, Collection<Player> viewers);

    public abstract void onMove(FakeEntity entity, Collection<Player> viewers, Location from);

    public abstract void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from);
}
