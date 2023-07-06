package fr.rhodless.bukkit.effect.entity.navigation;

import fr.rhodless.bukkit.effect.entity.navigation.examiner.MinecraftBlockExaminer;
import org.bukkit.Location;
import org.bukkit.util.Vector;

/*
 * This file is part of Akira.
 *
 * Copyright © 2021, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class VectorGoal {

    private final Vector goal;

    private final float leeway;

    public VectorGoal(Location destination, float leeway) {
        if (!MinecraftBlockExaminer.canStandIn(destination.getBlock().getType())) {
            destination = MinecraftBlockExaminer.findValidLocation(destination, 1);
        }

        goal = destination.toVector();

        this.leeway = leeway;

        goal.setX(goal.getBlockX());
        goal.setY(goal.getBlockY());
        goal.setZ(goal.getBlockZ());
    }

    //g
    public float getDistance(VectorNode from, VectorNode to) {
        return from.distanceTo(to);
    }

    //f
    public float getInitialCost(VectorNode node) {
        return node.heuristicDistance(goal);
    }

    //h
    public float heuristicDistance(VectorNode from) {
        return from.heuristicDistance(goal);
    }

    public boolean isFinished(VectorNode node) {
        double distanceSquared = node.getVector().distanceSquared(goal);
        return goal.equals(node.getLocation()) || distanceSquared <= leeway;
    }
}
