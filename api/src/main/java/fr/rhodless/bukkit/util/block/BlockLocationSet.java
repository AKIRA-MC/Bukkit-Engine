package fr.rhodless.bukkit.util.block;

import org.bukkit.block.Block;

import java.util.Collection;
import java.util.HashSet;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BlockLocationSet extends HashSet<BlockLocation> {

    public BlockLocationSet(Collection<? extends BlockLocation> collection) {
        super(collection);
    }

    @Override
    public boolean contains(Object o) {
        if (o instanceof Block) {
            return super.contains(new BlockLocation((Block) o));
        }

        return super.contains(o);
    }
}
