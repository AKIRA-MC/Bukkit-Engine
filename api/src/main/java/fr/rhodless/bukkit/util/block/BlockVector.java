package fr.rhodless.bukkit.util.block;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BlockVector implements Cloneable {

    protected int x;
    protected int y;
    protected int z;

    public BlockVector(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public BlockVector setX(int x) {
        this.x = x;
        return this;
    }

    public int getY() {
        return y;
    }

    public BlockVector setY(int y) {
        this.y = y;
        return this;
    }

    public int getZ() {
        return z;
    }

    public BlockVector setZ(int z) {
        this.z = z;
        return this;
    }

    public BlockVector add(int x, int y, int z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public BlockVector subtract(int x, int y, int z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }

    public BlockVector add(BlockVector blockVector) {
        x += blockVector.x;
        y += blockVector.y;
        z += blockVector.z;
        return this;
    }

    public BlockVector subtract(BlockVector blockVector) {
        x -= blockVector.x;
        y -= blockVector.y;
        z -= blockVector.z;
        return this;
    }

    public BlockVector zero() {
        x = 0;
        y = 0;
        z = 0;
        return this;
    }

    public BlockVector set(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public BlockVector copy(Block block) {
        x = block.getX();
        y = block.getY();
        z = block.getZ();
        return this;
    }

    public BlockVector copy(BlockVector blockVector) {
        x = blockVector.x;
        y = blockVector.y;
        z = blockVector.z;
        return this;
    }

    public Vector toVector() {
        return new Vector(x, y, z);
    }

    public Location toLocation(World world) {
        return new Location(world, x, y, z);
    }

    public Block toBlock(World world) {
        return world.getBlockAt(x, y, z);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BlockVector that = (BlockVector) o;
        return x == that.x && y == that.y && z == that.z;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + y;
        result = 31 * result + z;
        return result;
    }

    @Override
    protected BlockVector clone() {
        try {
            return (BlockVector) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
