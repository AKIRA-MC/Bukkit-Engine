package fr.rhodless.bukkit.util.block;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.List;
import java.util.Map;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */

/**
 * Bukkit {@link Block} store chunk internally, that can easily create memory leak
 * if we store {@link Block} instances in {@link List} or {@link Map}.
 * <p>
 * So that class provide us an alternative by storing only x, y, z and world name.
 * But hashCode and equals methods can match Bukkit {@link Block}.
 */
public class BlockLocation extends BlockVector implements Cloneable {

    private String worldName;

    private int worldHash;

    public BlockLocation(Block block) {
        this(block.getWorld(), block.getX(), block.getY(), block.getZ());
    }

    public BlockLocation(Location location) {
        this(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public BlockLocation(World world, int x, int y, int z) {
        this(world.getName(), world.hashCode(), x, y, z);
    }

    private BlockLocation(String worldName, int worldHash, int x, int y, int z) {
        super(x, y, z);
        this.worldName = worldName;
        this.worldHash = worldHash;
    }

    public String getWorldName() {
        return worldName;
    }

    /**
     * Returns the {@link World} associated.
     *
     * @return the {@link World}
     */
    public World getWorld() {
        if (worldName == null) {
            return null;
        }

        return Bukkit.getServer().getWorld(worldName);
    }

    public BlockLocation setWorld(World world) {
        if (world == null) {
            setWorld(null, 0);
        } else {
            setWorld(world.getName(), world.hashCode());
        }

        return this;
    }

    public BlockLocation setWorld(String worldName, int worldHash) {
        this.worldName = worldName;
        this.worldHash = worldHash;
        return this;
    }

    public boolean isWorld(World world) {
        if (worldName == null) {
            return world == null;
        }

        return world != null && world.hashCode() == worldHash && worldName.equals(world.getName());
    }

    /**
     * Returns the {@link Chunk} associated.
     *
     * @return the {@link Chunk}
     */
    public Chunk getChunk() {
        return getWorld().getChunkAt(x >> 4, z >> 4);
    }

    public boolean isChunkLoaded() {
        return getWorld().isChunkLoaded(x >> 4, z >> 4);
    }

    public Block getBlock() {
        return getWorld().getBlockAt(x, y, z);
    }

    /**
     * Returns the {@link Block} associated.
     *
     * @return the {@link Block}
     */
    public Location getLocation() {
        return new Location(getWorld(), (double) x, (double) y, (double) z);
    }

    @Override
    public BlockLocation setX(int x) {
        return (BlockLocation) super.setX(x);
    }

    @Override
    public BlockLocation setY(int y) {
        return (BlockLocation) super.setY(y);
    }

    @Override
    public BlockLocation setZ(int z) {
        return (BlockLocation) super.setZ(z);
    }

    @Override
    public BlockLocation add(int x, int y, int z) {
        return (BlockLocation) super.add(x, y, z);
    }

    @Override
    public BlockLocation subtract(int x, int y, int z) {
        return (BlockLocation) super.subtract(x, y, z);
    }

    @Override
    public BlockLocation add(BlockVector blockVector) {
        return (BlockLocation) super.add(blockVector);
    }

    @Override
    public BlockLocation subtract(BlockVector blockVector) {
        return (BlockLocation) super.subtract(blockVector);
    }

    @Override
    public BlockLocation zero() {
        return (BlockLocation) super.zero();
    }

    @Override
    public BlockLocation set(int x, int y, int z) {
        return (BlockLocation) super.set(x, y, z);
    }

    @Override
    public BlockLocation copy(Block block) {
        return (BlockLocation) super.copy(block);
    }

    @Override
    public BlockLocation copy(BlockVector blockVector) {
        return (BlockLocation) super.copy(blockVector);
    }

    /**
     * Check if a {@link BlockLocation} or a {@link Block} is equals to this {@link BlockLocation}.
     * <p>
     * Objects are equals if worldName, x, y, and z are equals.
     *
     * @param o the object to check
     * @return true if the object match to that BlockLocation
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null) {
            return false;
        }

        if (o instanceof BlockLocation) {
            BlockLocation that = (BlockLocation) o;
            return x == that.x && y == that.y && z == that.z && ((worldName != null)
                    ? (that.worldName != null && worldName.equals(that.worldName)) : (that.worldName == null));
        }

        if (o instanceof Block) {
            Block that2 = (Block) o;
            return x == that2.getX() && y == that2.getY() && z == that2.getZ() && worldName != null && worldName.equals(that2.getWorld().getName());
        }

        return false;
    }

    @Override
    public int hashCode() {
        return y << 24 ^ x ^ z ^ worldHash;
    }

    public BlockLocation clone() {
        return (BlockLocation) super.clone();
    }
}
