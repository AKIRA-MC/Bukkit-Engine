package fr.rhodless.bukkit.effect.entity.navigation;

import com.google.common.collect.Lists;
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
public class Path {

    private final VectorNode[] path;

    private int index = 0;

    public Path(Iterable<VectorNode> nodes) {
        path = toArray(nodes);
    }

    private VectorNode[] toArray(Iterable<VectorNode> nodes) {
        List<VectorNode> nodeList = Lists.newArrayList();
        for (VectorNode node : nodes) {
            nodeList.add(node);
        }
        return nodeList.toArray(new VectorNode[0]);
    }

    public Vector getCurrentVector() {
        return path[index].getVector();
    }

    public boolean isComplete() {
        return index >= path.length;
    }

    public void update() {
        if (!isComplete()) {
            ++index;
        }
    }

    public VectorNode[] getPath() {
        return path;
    }

    public List<Location> getPathLocations(World world) {
        List<Location> locations = Lists.newArrayList();

        for (VectorNode node : path) {
            locations.add(node.getLocation(world));
        }

        return locations;
    }
}
