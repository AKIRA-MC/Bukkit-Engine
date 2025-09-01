package fr.akiramc.bukkit.util.schematics.paster;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange.EncodedBlock;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.schematics.data.SchematicData;
import fr.akiramc.bukkit.util.schematics.event.SchematicEvent;
import fr.akiramc.bukkit.util.schematics.event.BlockInfo;
import fr.akiramc.bukkit.util.schematics.util.Tag;
import net.minecraft.server.v1_8_R3.BlockPosition;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;

import java.util.*;

/**
 * Handles block placement for schematics
 */
public class BlockPaster {
    
    private final Location origin;
    private final SchematicData data;
    private final SchematicEvent event;
    private final boolean async;
    private boolean logging = false;
    
    // Results
    private final Map<Vector3i, List<EncodedBlock>> encodedBlocks = new HashMap<>();
    private final List<TileEntityData> tileEntitiesToPaste = new ArrayList<>();
    
    // Progress tracking
    private long lastLogTime = 0;
    private long startTime = 0;
    
    public BlockPaster(Location origin, SchematicData data, SchematicEvent event, boolean async) {
        this.origin = origin;
        this.data = data;
        this.event = event;
        this.async = async;
    }
    
    public void setLogging(boolean logging) {
        this.logging = logging;
        this.startTime = System.currentTimeMillis();
        this.lastLogTime = startTime;
    }
    
    /**
     * Paste all blocks from the schematic
     */
    public void pasteBlocks() {
        int totalBlocks = data.getTotalBlocks();
        int processedBlocks = 0;
        
        for (int x = 0; x < data.getWidth(); x++) {
            for (int y = 0; y < data.getHeight(); y++) {
                for (int z = 0; z < data.getLength(); z++) {
                    pasteBlock(x, y, z);
                    processedBlocks++;
                    
                    if (logging) {
                        logProgress(processedBlocks, totalBlocks);
                    }
                }
            }
        }
    }
    
    /**
     * Paste a single block
     */
    private void pasteBlock(int x, int y, int z) {
        // Get block data
        short blockId = data.getBlockAt(x, y, z);
        byte blockData = data.getDataAt(x, y, z);
        Material material = Material.getMaterial(blockId);
        
        if (material == null) {
            return;
        }
        
        // Calculate world location
        Location worldLocation = new Location(
            origin.getWorld(),
            origin.getX() + x,
            origin.getY() + y,
            origin.getZ() + z
        );
        
        // Apply event transformation
        BlockInfo blockInfo = event.onPaste(worldLocation, new BlockInfo(material, blockData));
        if (blockInfo == null) {
            return;
        }
        
        material = blockInfo.material;
        blockData = blockInfo.data;
        
        // Skip air blocks with special handling
        if (material == Material.AIR) {
            if (blockInfo.data == 1) {
                blockInfo.data = 0;
            } else if (blockInfo.data == 0) {
                return;
            }
        }
        
        // Check for special blocks that need special handling
        boolean isSpecialBlock = isSpecialBlock(material);
        
        // Check for tile entity
        BlockPosition blockPos = new BlockPosition(x, y, z);
        boolean hasTileEntity = data.hasTileEntity(blockPos);
        
        if (async) {
            handleAsyncBlock(worldLocation, material, blockData, blockPos, 
                           isSpecialBlock, hasTileEntity);
        } else {
            handleSyncBlock(worldLocation, material, blockData, blockPos, 
                          isSpecialBlock, hasTileEntity);
        }
    }
    
    /**
     * Handle block placement in async mode
     */
    private void handleAsyncBlock(Location location, Material material, byte data,
                                  BlockPosition schematicPos, boolean isSpecial, 
                                  boolean hasTileEntity) {
        if (isSpecial || hasTileEntity) {
            // Queue for later processing on main thread
            TileEntityData tileData = new TileEntityData(
                location, material, data, schematicPos,
                hasTileEntity ? this.data.getTileEntity(schematicPos) : null,
                isSpecial
            );
            tileEntitiesToPaste.add(tileData);
        } else {
            // Set block in native data palette
            BlockUtils.setBlockInNativeDataPalette(
                location.getWorld(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ(),
                material.getId(),
                data
            );
            
            // Queue for packet sending
            Vector3i chunkPos = new Vector3i(
                location.getBlockX() >> 4, 0, location.getBlockZ() >> 4
            );
            
            List<EncodedBlock> chunkBlocks = encodedBlocks.computeIfAbsent(
                chunkPos, k -> new ArrayList<>()
            );
            
            int globalId = (material.getId() << 4) | (data & 15);
            chunkBlocks.add(new EncodedBlock(
                globalId,
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
            ));
        }
    }
    
    /**
     * Handle block placement in sync mode
     */
    private void handleSyncBlock(Location location, Material material, byte data,
                                 BlockPosition schematicPos, boolean isSpecial,
                                 boolean hasTileEntity) {
        
        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
            Block block = location.getBlock();
            block.setTypeIdAndData(material.getId(), data, false);
            
            if (hasTileEntity) {
                TileEntityData tileData = new TileEntityData(
                    location, material, data, schematicPos,
                    this.data.getTileEntity(schematicPos), false
                );
                tileEntitiesToPaste.add(tileData);
            }
        });
    }
    
    /**
     * Send block change packets to players
     */
    public void sendBlockChangePackets() {
        for (Map.Entry<Vector3i, List<EncodedBlock>> entry : encodedBlocks.entrySet()) {
            Vector3i chunkPos = entry.getKey();
            EncodedBlock[] blocks = entry.getValue().toArray(new EncodedBlock[0]);
            
            // Initialize chunk lighting
            Chunk chunk = origin.getWorld().getChunkAt(chunkPos.getX(), chunkPos.getZ());
            ((CraftChunk) chunk).getHandle().initLighting();
            
            // Create and send packet
            WrapperPlayServerMultiBlockChange packet = new WrapperPlayServerMultiBlockChange(
                chunkPos, false, blocks
            );
            
            BlockUtils.getPlayersChunkMap(origin).forEach(player -> 
                PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet)
            );
        }
    }
    
    /**
     * Check if a material requires special handling
     */
    private boolean isSpecialBlock(Material material) {
        return material == Material.SIGN ||
               material == Material.WALL_SIGN ||
               material == Material.SKULL ||
               material == Material.COMMAND ||
               material == Material.BANNER ||
               material == Material.FLOWER_POT ||
               material.name().contains("HEAD");
    }
    
    /**
     * Log progress during paste operation
     */
    private void logProgress(int current, int total) {
        long now = System.currentTimeMillis();
        
        if (now - lastLogTime < 10000) { // Log every 10 seconds
            return;
        }
        
        lastLogTime = now;
        float progress = (float) current / total;
        long elapsed = now - startTime;
        long remaining = Math.round((total - current) * elapsed / (float) current / 1000);
        
        Bukkit.getLogger().info(String.format(
            "Pasting progress: %.1f%% (%d/%d blocks, ~%d seconds remaining)",
            progress * 100, current, total, remaining
        ));
    }
    
    // Getters
    public List<TileEntityData> getTileEntitiesToPaste() {
        return tileEntitiesToPaste;
    }
    
    public Map<Vector3i, List<EncodedBlock>> getEncodedBlocks() {
        return encodedBlocks;
    }
    
    /**
     * Data class for tile entities
     */
    public static class TileEntityData {
        public final Location location;
        public final Material material;
        public final byte data;
        public final BlockPosition schematicPosition;
        public final Map<String, Tag> tileData;
        public final boolean isSpecialBlock;
        
        public TileEntityData(Location location, Material material, byte data,
                             BlockPosition schematicPosition, Map<String, Tag> tileData,
                             boolean isSpecialBlock) {
            this.location = location;
            this.material = material;
            this.data = data;
            this.schematicPosition = schematicPosition;
            this.tileData = tileData;
            this.isSpecialBlock = isSpecialBlock;
        }
    }
}