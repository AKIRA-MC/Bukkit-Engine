package fr.akiramc.bukkit.util.schematics.event;

import org.bukkit.Location;
import org.bukkit.Material;

/**
 * Event handler for schematic operations
 * Can be extended to customize schematic pasting behavior
 */
public class SchematicEvent {
    
    /**
     * Called when a block is about to be pasted
     * 
     * @param location The location where the block will be placed
     * @param blockInfo The block information
     * @return Modified block info, or null to skip this block
     */
    public BlockInfo onPaste(Location location, BlockInfo blockInfo) {
        return blockInfo;
    }
    
    /**
     * Called when the paste operation is complete
     * 
     * @param width The width of the pasted schematic
     * @param length The length of the pasted schematic
     */
    public void onPasteEnd(short width, short length) {
        // Override in subclass if needed
    }
    
    /**
     * Called when the schematic file is not found
     */
    public void onFileNotFound() {
        // Override in subclass if needed
    }
    
    /**
     * Called before paste starts
     * 
     * @param totalBlocks The total number of blocks to paste
     */
    public void onPasteStart(int totalBlocks) {
        // Override in subclass if needed
    }
    
    /**
     * Called periodically during paste for progress updates
     * 
     * @param current The current number of blocks pasted
     * @param total The total number of blocks to paste
     * @param percentComplete The percentage complete
     */
    public void onProgress(int current, int total, float percentComplete) {
        // Override in subclass if needed
    }
    
    /**
     * Called when an error occurs during paste
     * 
     * @param error The error that occurred
     * @param location The location where the error occurred (may be null)
     */
    public void onError(Exception error, Location location) {
        // Override in subclass if needed
    }
}