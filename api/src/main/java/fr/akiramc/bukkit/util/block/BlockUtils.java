package fr.akiramc.bukkit.util.block;

import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;

import java.lang.reflect.Field;
import java.util.List;

public class BlockUtils {
    public static void setBlockInNativeDataPalette(Location location, org.bukkit.Material material, byte data) {
        setBlockInNativeDataPalette(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ(), material.getId(), data);
    }

    public static void setBlockInNativeDataPalette(Location location, org.bukkit.Material material) {
        setBlockInNativeDataPalette(location.getWorld(), location.getBlockX(), location.getBlockY(),
                location.getBlockZ(), material.getId(), (byte) 0);
    }

    public static void setBlockInNativeDataPalette(org.bukkit.World world, int x, int y, int z, int blockId, byte data) {
        try {
            WorldServer nmsWorld = ((CraftWorld) world).getHandle();
            Chunk nmsChunk = nmsWorld.getChunkAt(x >> 4, z >> 4);
            IBlockData ibd = Block.getByCombinedId(blockId + (data << 12));

            if (y < 0 || y > 255) {
                return;
            }

            ChunkSection cs = nmsChunk.getSections()[y >> 4];
            if (cs == null) {
                cs = new ChunkSection(y >> 4 << 4, !nmsWorld.worldProvider.o());
                nmsChunk.getSections()[y >> 4] = cs;
            }

            cs.setType(x & 15, y & 15, z & 15, ibd);
            nmsChunk.tileEntities.remove(new BlockPosition(x, y, z));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static WrapperPlayServerMultiBlockChange.EncodedBlock getEncodedBlock(Location location, org.bukkit.Material material, byte data) {
        int globalId = (material.getId() << 4) | (data & 15);
        return new WrapperPlayServerMultiBlockChange.EncodedBlock(globalId, location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public static Vector3i getChunkPosition(Location location) {
        return new Vector3i(location.getBlockX() >> 4, 0, location.getBlockZ() >> 4);
    }

    public static List<CraftPlayer> getPlayersChunkMap(Location location) {
        PlayerChunkMap playerChunkMap = ((CraftWorld) location.getWorld()).getHandle().getPlayerChunkMap();
        List<EntityPlayer> players;

        try {
            Field managedPlayersField = playerChunkMap.getClass().getDeclaredField("managedPlayers");
            managedPlayersField.setAccessible(true);
            players = (List<EntityPlayer>) managedPlayersField.get(playerChunkMap);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return players.stream().map(EntityPlayer::getBukkitEntity).toList();
    }
}