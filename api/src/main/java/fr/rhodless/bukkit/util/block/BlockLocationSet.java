package fr.rhodless.bukkit.util.block;

import org.bukkit.block.Block;

import java.util.Collection;
import java.util.HashSet;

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
