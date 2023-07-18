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
public class BlockTriangleCuboid implements BlockArea, Cloneable {

    private final BlockLocation pos1;
    private final BlockLocation pos2;
    private final BlockLocation pos3;

    private BlockLocation posMin;
    private BlockLocation posMax;

    private Collection<Block> contentCache;

    public BlockTriangleCuboid(BlockLocation pos1, BlockLocation pos2, BlockLocation pos3) {
        Preconditions.checkNotNull(pos1);
        Preconditions.checkNotNull(pos2);
        Preconditions.checkNotNull(pos3);

        Preconditions.checkArgument(pos1.getWorld() == pos2.getWorld()
                && pos2.getWorld() == pos3.getWorld(), "pos1, pos2 and pos3 must have same world!");

        this.pos1 = pos1.clone();
        this.pos2 = pos2.clone();
        this.pos3 = pos3.clone();

        posMin = pos1.clone();
        posMax = pos2.clone();

        posMin.setX(Math.min(pos1.getX(), Math.min(pos2.getX(), pos3.getX())));
        posMin.setY(Math.min(pos1.getY(), Math.min(pos2.getY(), pos3.getY())));
        posMin.setZ(Math.min(pos1.getZ(), Math.min(pos2.getZ(), pos3.getZ())));

        posMax.setX(Math.max(pos1.getX(), Math.max(pos2.getX(), pos3.getX())));
        posMax.setY(Math.max(pos1.getY(), Math.max(pos2.getY(), pos3.getY())));
        posMax.setZ(Math.max(pos1.getZ(), Math.max(pos2.getZ(), pos3.getZ())));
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
                        double d1 = (x - pos2.getX()) * (pos1.getZ() - pos2.getZ()) - (pos1.getX() - pos2.getX()) * (z - pos2.getZ());
                        double d2 = (x - pos3.getX()) * (pos2.getZ() - pos3.getZ()) - (pos2.getX() - pos3.getX()) * (z - pos3.getZ());
                        double d3 = (x - pos1.getX()) * (pos3.getZ() - pos1.getZ()) - (pos3.getX() - pos1.getX()) * (z - pos1.getZ());

                        if ((d1 < 0 || d2 < 0 || d3 < 0) && (d1 > 0 || d2 > 0 || d3 > 0)) {
                            continue;
                        }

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

        BlockTriangleCuboid blocks = (BlockTriangleCuboid) o;

        return posMin.equals(blocks.posMin) && posMax.equals(blocks.posMax);
    }

    @Override
    public int hashCode() {
        int result = posMin.hashCode();
        result = 31 * result + posMax.hashCode();
        return result;
    }

    @Override
    public BlockTriangleCuboid clone() {
        try {
            BlockTriangleCuboid cuboid = (BlockTriangleCuboid) super.clone();
            cuboid.posMin = posMin.clone();
            cuboid.posMax = posMax.clone();
            cuboid.contentCache = null;
            return cuboid;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
