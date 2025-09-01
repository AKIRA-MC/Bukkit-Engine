package fr.akiramc.bukkit.util.schematics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.schematics.loader.ChunkLoader;
import fr.akiramc.bukkit.util.schematics.loader.SchematicLoader;
import fr.akiramc.bukkit.util.schematics.paster.BlockPaster;
import fr.akiramc.bukkit.util.schematics.paster.TileEntityPaster;
import fr.akiramc.bukkit.util.schematics.data.SchematicData;
import fr.akiramc.bukkit.util.schematics.event.SchematicEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Main class for handling schematic operations
 */
public class Schematic {

    private final File schematicFile;
    private final SchematicConfiguration configuration;
    private final SchematicLoader loader;
    private final ChunkLoader chunkLoader;

    // Constructors with backward compatibility
    public Schematic(File file) {
        this(file, SchematicConfiguration.builder().build());
    }

    public Schematic(File file, boolean async) {
        this(file, SchematicConfiguration.builder()
                .async(async)
                .build());
    }

    public Schematic(File file, boolean async, boolean offset) {
        this(file, SchematicConfiguration.builder()
                .async(async)
                .useOffset(offset)
                .build());
    }

    public Schematic(File file, boolean async, boolean offset, boolean unloadChunks) {
        this(file, SchematicConfiguration.builder()
                .async(async)
                .useOffset(offset)
                .unloadChunks(unloadChunks)
                .build());
    }

    public Schematic(File file, SchematicConfiguration configuration) {
        this.schematicFile = file;
        this.configuration = configuration;
        this.loader = new SchematicLoader();
        this.chunkLoader = new ChunkLoader();
    }

    /**
     * Paste the schematic at the specified location
     */
    public void paste(Location location, boolean log) {
        paste(location, log, new SchematicEvent());
    }

    /**
     * Paste the schematic at the specified location with custom event handling
     */
    public void paste(Location location, boolean log, SchematicEvent event) {
        if (!schematicFile.exists()) {
            event.onFileNotFound();
            return;
        }

        if (configuration.isAsync()) {
            BukkitAPI.getExecutorService().execute(() ->
                    executePaste(location, log, event));
        } else {
            executePaste(location, log, event);
        }
    }

    /**
     * Execute the paste operation
     */
    private void executePaste(Location location, boolean log, SchematicEvent event) {
        try {
            long startTime = System.currentTimeMillis();

            if (log) {
                Bukkit.getLogger().info("Loading schematic: " + schematicFile.getName());
            }

            // Load schematic data
            SchematicData schematicData = loader.load(schematicFile);

            // Apply offset if configured
            Location pasteLocation = applyOffset(location, schematicData);

            if (log) {
                logSchematicInfo(schematicData, pasteLocation);
            }

            // Process based on sync/async mode
            if (configuration.isAsync()) {
                pasteAsync(pasteLocation, schematicData, event, log, startTime);
            } else {
                pasteSync(pasteLocation, schematicData, event, log, startTime);
            }

        } catch (Exception e) {
            Bukkit.getLogger().log(Level.SEVERE, "Failed to paste schematic", e);
            throw new RuntimeException("Failed to paste schematic: " + e.getMessage(), e);
        }
    }

    /**
     * Apply offset to the paste location if configured
     */
    private Location applyOffset(Location location, SchematicData data) {
        if (!configuration.isUseOffset()) {
            return location.clone();
        }

        Location result = location.clone();
        result.add(data.getOffsetX(), data.getOffsetY(), data.getOffsetZ());

        if (data.hasOffset()) {
            Bukkit.getLogger().info(String.format("Applied offset: X=%d, Y=%d, Z=%d",
                    data.getOffsetX(), data.getOffsetY(), data.getOffsetZ()));
        }

        return result;
    }

    /**
     * Paste schematic synchronously
     */
    private void pasteSync(Location location, SchematicData data,
                           SchematicEvent event, boolean log, long startTime) {
        BlockPaster paster = new BlockPaster(location, data, event, false);
        paster.setLogging(log);

        // Paste blocks synchronously
        paster.pasteBlocks();

        // Handle tile entities
        TileEntityPaster tileEntityPaster = new TileEntityPaster(location);
        tileEntityPaster.pasteTileEntities(paster.getTileEntitiesToPaste());

        if (log) {
            long duration = System.currentTimeMillis() - startTime;
            Bukkit.getLogger().info("Schematic pasted successfully in " + duration + "ms");
        }

        event.onPasteEnd(data.getWidth(), data.getLength());
    }

    /**
     * Paste schematic asynchronously
     */
    private void pasteAsync(Location location, SchematicData data,
                            SchematicEvent event, boolean log, long startTime) {
        // Calculate required chunks
        ChunkLoader.ChunkRegion region = chunkLoader.calculateChunkRegion(
                location, data.getWidth(), data.getLength());

        // Load chunks asynchronously
        CompletableFuture<Void> chunkLoadFuture = chunkLoader.loadChunks(
                location.getWorld(), region, configuration.isUnloadChunks());

        // When chunks are loaded, paste the schematic
        chunkLoadFuture.thenRun(() -> {
            if (log) {
                Bukkit.getLogger().info("All chunks loaded, starting paste operation");
            }

            // Create block paster
            BlockPaster paster = new BlockPaster(location, data, event, true);
            paster.setLogging(log);

            // Paste blocks
            paster.pasteBlocks();

            // Send block change packets
            paster.sendBlockChangePackets();

            // Handle tile entities on main thread
            if (!paster.getTileEntitiesToPaste().isEmpty()) {
                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
                    TileEntityPaster tileEntityPaster = new TileEntityPaster(location);
                    tileEntityPaster.pasteTileEntities(paster.getTileEntitiesToPaste());
                });
            }

            // Unload chunks if configured
            if (configuration.isUnloadChunks()) {
                Bukkit.getScheduler().runTaskLater(BukkitAPI.getPlugin(), () -> {
                    chunkLoader.unloadChunks(location.getWorld(), region);
                }, 20L);
            }

            if (log) {
                long duration = System.currentTimeMillis() - startTime;
                Bukkit.getLogger().info("Schematic pasted successfully in " + duration + "ms");
            }

            event.onPasteEnd(data.getWidth(), data.getLength());

        }).exceptionally(throwable -> {
            Bukkit.getLogger().log(Level.SEVERE, "Failed to load chunks for schematic", throwable);
            return null;
        });
    }

    /**
     * Log schematic information
     */
    private void logSchematicInfo(SchematicData data, Location location) {
        Bukkit.getLogger().info(String.format(
                "Pasting %dx%dx%d schematic at %s",
                data.getWidth(), data.getHeight(), data.getLength(),
                formatLocation(location)));
    }

    /**
     * Format location for logging
     */
    private String formatLocation(Location loc) {
        return String.format("(%d, %d, %d in %s)",
                loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(),
                loc.getWorld().getName());
    }

    // Getters
    public File getSchematicFile() {
        return schematicFile;
    }

    public SchematicConfiguration getConfiguration() {
        return configuration;
    }
}