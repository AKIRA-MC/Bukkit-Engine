package fr.rhodless.bukkit.util.block.area;

import org.bukkit.Location;
import org.bukkit.block.Block;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */

/**
 * The block area interface.
 */
public interface BlockArea extends Iterable<Block>, Cloneable {

    /**
     * Returns whether the given block is inside the {@link BlockArea}.
     *
     * @param block the block whose presence in this BlockArea is to be tested
     * @return <code>true</code> if the specified element is inside the BlockArea
     */
    boolean contains(Block block);

    /**
     * Returns whether the given location is inside the {@link BlockArea}.
     *
     * @param location the location whose presence in this BlockArea is to be tested
     * @return <code>true</code> if the specified element is inside the BlockArea
     */
    boolean contains(Location location);

    BlockArea clone();
}
