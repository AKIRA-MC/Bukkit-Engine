package fr.rhodless.bukkit.effect.entity;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface FakeEntityTrackerProperties {

    int getVisibilityTicks();

    void setVisibilityTicks(int visibilityTicks);

    int getViewDistance();

    void setViewDistance(int viewDistance);
}
