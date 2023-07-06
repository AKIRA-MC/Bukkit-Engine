package fr.rhodless.bukkit.effect.entity.navigation;

import fr.rhodless.bukkit.effect.entity.navigation.examiner.MinecraftBlockExaminer;
import fr.rhodless.bukkit.effect.entity.navigation.source.ChunkBlockSource;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2021, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class AStarNavigation {

    private final Location destination;
    private final Location start;

    private final VectorGoal goal;
    private final VectorNode startNode;

    private Path path;
    private Vector nextDest;

    //private final AStarMachine ASTAR = AStarMachine.createWithDefaultStorage();

    public AStarNavigation(Location start, Location destination) {
        this.start = start;
        this.destination = destination;

        goal = new VectorGoal(destination, 1);
        startNode = new VectorNode(start, destination, goal, start,
                new ChunkBlockSource(start, 64), new MinecraftBlockExaminer());
    }

    public void createPath(World world, LocationCallback locationCallback) {
        if (path != null) {
            locationCallback.onSuccess(path.getPathLocations(world));
        }

        //path = ASTAR.runFully(goal, startNode, 500000);

        locationCallback.onSuccess(path.getPathLocations(world));
    }

    public Location getDestination() {
        return destination;
    }

    public void stop() {
        path = null;
    }

    public interface LocationCallback {

        void onSuccess(List<Location> locations);
    }
}
