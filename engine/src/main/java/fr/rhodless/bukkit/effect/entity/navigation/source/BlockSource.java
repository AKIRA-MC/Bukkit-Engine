package fr.rhodless.bukkit.effect.entity.navigation.source;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.Vector;

/*
 * This file is part of Akira.
 *
 * Copyright © 2021, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public abstract class BlockSource {

    public abstract int getBlockID(int x, int y, int z);

    public Material getBlockType(int x, int y, int z) {
        return Material.getMaterial(getBlockID(x, y, z));
    }

    public Material getBlockType(Vector location) {
        return getBlockType(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public abstract World getWorld();
}
