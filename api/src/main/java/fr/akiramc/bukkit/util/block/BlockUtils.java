package fr.akiramc.bukkit.util.block;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;

public class BlockUtils {
    public static void setBlockInNativeDataPalette(org.bukkit.World world, int x, int y, int z, int blockId, byte data) {
        World nmsWorld = ((CraftWorld) world).getHandle();
        Chunk nmsChunk = nmsWorld.getChunkAt(x >> 4, z >> 4);
        IBlockData ibd = Block.getByCombinedId(blockId + (data << 12));

        ChunkSection cs = nmsChunk.getSections()[y >> 4];
        if (cs == null) {
            cs = new ChunkSection(y >> 4 << 4, !nmsWorld.worldProvider.o());
            nmsChunk.getSections()[y >> 4] = cs;
        }

        cs.setType(x & 15, y & 15, z & 15, ibd);
        nmsWorld.notify(new BlockPosition(x, y, z));
    }
}
