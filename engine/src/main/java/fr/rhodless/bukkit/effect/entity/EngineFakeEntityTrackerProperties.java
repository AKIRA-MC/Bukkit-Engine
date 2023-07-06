package fr.rhodless.bukkit.effect.entity;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineFakeEntityTrackerProperties implements FakeEntityTrackerProperties {

    private int randTicks;
    private int visibilityTicks = 20;
    private int viewDistance = 48;

    public int getRandTicks() {
        return randTicks;
    }

    public void setRandTicks(int randTicks) {
        this.randTicks = randTicks;
    }

    @Override
    public int getVisibilityTicks() {
        return visibilityTicks;
    }

    @Override
    public void setVisibilityTicks(int visibilityTicks) {
        this.visibilityTicks = visibilityTicks;
    }

    @Override
    public int getViewDistance() {
        return viewDistance;
    }

    @Override
    public void setViewDistance(int viewDistance) {
        this.viewDistance = viewDistance;
    }
}
