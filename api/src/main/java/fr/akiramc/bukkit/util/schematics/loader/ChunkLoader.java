package fr.akiramc.bukkit.util.schematics.loader;

import com.github.retrooper.packetevents.util.Vector3i;
import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles chunk loading and unloading for schematic operations
 */
public class ChunkLoader {

    /**
     * Represents a region of chunks
     */
    public static class ChunkRegion {
        private final Set<Vector3i> chunks;
        private final int minX, maxX, minZ, maxZ;

        public ChunkRegion(int startX, int endX, int startZ, int endZ) {
            this.chunks = new HashSet<>();

            // Calculate chunk boundaries
            this.minX = startX >> 4;
            this.maxX = endX >> 4;
            this.minZ = startZ >> 4;
            this.maxZ = endZ >> 4;

            // Populate chunk set
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    chunks.add(new Vector3i(x, 0, z));
                }
            }
        }

        public Set<Vector3i> getChunks() {
            return chunks;
        }

        public int getTotalChunks() {
            return chunks.size();
        }

        public boolean contains(int chunkX, int chunkZ) {
            return chunks.contains(new Vector3i(chunkX, 0, chunkZ));
        }
    }

    /**
     * Calculate required chunks for a schematic region
     */
    public ChunkRegion calculateChunkRegion(org.bukkit.Location location,
                                            short width, short length) {
        int startX = location.getBlockX();
        int endX = location.getBlockX() + width - 1;
        int startZ = location.getBlockZ();
        int endZ = location.getBlockZ() + length - 1;

        return new ChunkRegion(startX, endX, startZ, endZ);
    }

    /**
     * Load chunks asynchronously using the new async API
     */
    public CompletableFuture<Void> loadChunks(World world, ChunkRegion region,
                                              boolean preventUnload) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        Set<Vector3i> chunks = region.getChunks();
        AtomicInteger loadedCount = new AtomicInteger(0);
        int totalChunks = chunks.size();

        // Create unload prevention listener if needed
        ChunkUnloadListener listener = null;
        if (preventUnload) {
            listener = new ChunkUnloadListener(region);
            ChunkUnloadListener finalListener = listener;
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () ->
                    Bukkit.getPluginManager().registerEvents(finalListener, BukkitAPI.getPlugin()));
        }

        ChunkUnloadListener finalListener = listener;

        // Log start
        Bukkit.getLogger().info("Loading " + totalChunks + " chunks asynchronously...");
        long startTime = System.currentTimeMillis();

        // Load each chunk asynchronously
        for (Vector3i chunkPos : chunks) {
            world.getChunkAt(chunkPos.getX(), chunkPos.getZ());
            int loaded = loadedCount.incrementAndGet();

            if (loaded == totalChunks) {
                long duration = System.currentTimeMillis() - startTime;
                Bukkit.getLogger().info("All chunks loaded in " + duration + "ms");

                // Unregister listener after a delay if it exists
                if (finalListener != null) {
                    Bukkit.getScheduler().runTaskLater(BukkitAPI.getPlugin(), () -> HandlerList.unregisterAll(finalListener), 400L);
                }

                future.complete(null);
            }
        }

        // Handle empty region edge case
        if (chunks.isEmpty()) {
            future.complete(null);
        }

        return future;
    }

    /**
     * Unload chunks in a region
     */
    public void unloadChunks(World world, ChunkRegion region) {
        int unloaded = 0;
        for (Vector3i chunkPos : region.getChunks()) {
            if (world.unloadChunk(chunkPos.getX(), chunkPos.getZ(), true, false, true)) {
                unloaded++;
            }
        }

        if (unloaded > 0) {
            Bukkit.getLogger().info("Unloaded " + unloaded + " chunks");
        }
    }

    /**
     * Listener to prevent chunk unloading during paste operation
     */
    private static class ChunkUnloadListener implements Listener {
        private final ChunkRegion region;

        public ChunkUnloadListener(ChunkRegion region) {
            this.region = region;
        }

        @EventHandler
        public void onChunkUnload(ChunkUnloadEvent event) {
            Chunk chunk = event.getChunk();
            if (region.contains(chunk.getX(), chunk.getZ())) {
                event.setCancelled(true);
            }
        }
    }
}