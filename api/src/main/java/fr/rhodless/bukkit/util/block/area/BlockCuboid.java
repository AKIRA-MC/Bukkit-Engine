package fr.rhodless.bukkit.util.block.area;

import com.google.common.base.Preconditions;
import fr.rhodless.bukkit.util.block.BlockLocation;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BlockCuboid implements BlockArea, Cloneable {

    private BlockLocation posMin;
    private BlockLocation posMax;

    private Collection<Block> contentCache;

    public BlockCuboid(BlockLocation pos1, BlockLocation pos2) {
        Preconditions.checkNotNull(pos1);
        Preconditions.checkNotNull(pos2);
        Preconditions.checkArgument(pos1.getWorld() == pos2.getWorld(), "pos1 and pos2 must have same world!");

        posMin = pos1.clone();
        posMax = pos2.clone();

        posMin.setX(Math.min(pos1.getX(), pos2.getX()));
        posMin.setY(Math.min(pos1.getY(), pos2.getY()));
        posMin.setZ(Math.min(pos1.getZ(), pos2.getZ()));

        posMax.setX(Math.max(pos1.getX(), pos2.getX()));
        posMax.setY(Math.max(pos1.getY(), pos2.getY()));
        posMax.setZ(Math.max(pos1.getZ(), pos2.getZ()));
    }

    public BlockLocation getPosMin() {
        return posMin;
    }

    public BlockLocation getPosMax() {
        return posMax;
    }

    @Override
    public boolean contains(Block block) {
        return block.getX() >= posMin.getX() && block.getX() <= posMax.getX() && block.getY() >= posMin.getY()
                && block.getY() <= posMax.getY() && block.getZ() >= posMin.getZ() && block.getZ() <= posMax.getZ()
                && posMin.isWorld(block.getWorld());
    }

    @Override
    public boolean contains(Location location) {
        return location.getBlockX() >= posMin.getX() && location.getBlockX() <= posMax.getX() && location.getBlockY() >= posMin.getY()
                && location.getBlockY() <= posMax.getY() && location.getBlockZ() >= posMin.getZ()
                && location.getBlockZ() <= posMax.getZ() && posMin.isWorld(location.getWorld());
    }

    @Override
    public Iterator<Block> iterator() {
        if (contentCache == null) {
            contentCache = new ArrayList<>();

            for (int x = posMin.getX(); x <= posMax.getX(); ++x) {
                for (int z = posMin.getZ(); z <= posMax.getZ(); ++z) {
                    for (int y = posMin.getY(); y <= posMax.getY(); ++y) {
                        contentCache.add(posMin.getWorld().getBlockAt(x, y, z));
                    }
                }
            }

            contentCache = Collections.unmodifiableCollection(contentCache);
        }

        return contentCache.iterator();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        BlockCuboid blocks = (BlockCuboid) o;

        return posMin.equals(blocks.posMin) && posMax.equals(blocks.posMax);
    }

    @Override
    public int hashCode() {
        int result = posMin.hashCode();
        result = 31 * result + posMax.hashCode();
        return result;
    }

    @Override
    public BlockCuboid clone() {
        try {
            BlockCuboid cuboid = (BlockCuboid) super.clone();
            cuboid.posMin = posMin.clone();
            cuboid.posMax = posMax.clone();
            cuboid.contentCache = null;
            return cuboid;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
