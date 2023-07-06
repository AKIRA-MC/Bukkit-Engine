package fr.rhodless.bukkit.effect.entity.navigation.source;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;

/*
 * This file is part of Akira.
 *
 * Copyright © 2021, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class ChunkBlockSource extends ChunkBlockSourceCache<Chunk> {

    public ChunkBlockSource(Location location, float radius) {
        super(location, radius);
    }

    protected ChunkBlockSource(World world, int x, int z, float radius) {
        super(world, x, z, radius);
    }

    @Override
    protected Chunk getChunkObject(int x, int z) {
        return world.getChunkAt(x, z);
    }

    @Override
    protected int getID(Chunk chunk, int x, int y, int z) {
        return chunk.getBlock(x, y, z).getTypeId();
    }

    @Override
    protected int getLightLevel(Chunk chunk, int x, int y, int z) {
        return chunk.getBlock(x, y, z).getLightLevel();
    }
}
