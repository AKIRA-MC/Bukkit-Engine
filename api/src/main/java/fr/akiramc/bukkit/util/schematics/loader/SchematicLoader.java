package fr.akiramc.bukkit.util.schematics.loader;

import fr.akiramc.bukkit.util.schematics.data.SchematicData;
import fr.akiramc.bukkit.util.schematics.util.*;
import net.minecraft.server.v1_8_R3.BlockPosition;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Handles loading and parsing of schematic files
 */
public class SchematicLoader {
    
    /**
     * Load a schematic file
     */
    public SchematicData load(File file) throws IOException, DataException {
        if (!file.exists()) {
            throw new IOException("Schematic file does not exist: " + file.getAbsolutePath());
        }
        
        try (NBTInputStream nbtStream = new NBTInputStream(
                new GZIPInputStream(new FileInputStream(file)))) {
            
            NamedTag rootTag = nbtStream.readNamedTag();
            validateSchematicTag(rootTag);
            
            CompoundTag schematicTag = (CompoundTag) rootTag.getTag();
            Map<String, Tag> schematic = schematicTag.getValue();
            
            validateRequiredTags(schematic);
            
            return parseSchematicData(schematic);
        }
    }
    
    /**
     * Validate that the root tag is a valid schematic
     */
    private void validateSchematicTag(NamedTag rootTag) throws DataException {
        if (!rootTag.getName().equals("Schematic")) {
            throw new DataException("Invalid schematic file: root tag is not 'Schematic'");
        }
    }
    
    /**
     * Validate that required tags are present
     */
    private void validateRequiredTags(Map<String, Tag> schematic) throws DataException {
        String[] requiredTags = {"Width", "Length", "Height", "Blocks", "Data"};
        
        for (String tag : requiredTags) {
            if (!schematic.containsKey(tag)) {
                throw new DataException("Schematic file is missing required tag: " + tag);
            }
        }
    }
    
    /**
     * Parse schematic data from tags
     */
    private SchematicData parseSchematicData(Map<String, Tag> schematic) 
            throws DataException {
        
        // Get dimensions
        short width = getTag(schematic, "Width", ShortTag.class).getValue();
        short length = getTag(schematic, "Length", ShortTag.class).getValue();
        short height = getTag(schematic, "Height", ShortTag.class).getValue();
        
        // Get block data
        byte[] blockIds = getTag(schematic, "Blocks", ByteArrayTag.class).getValue();
        byte[] blockData = getTag(schematic, "Data", ByteArrayTag.class).getValue();
        
        // Process block IDs (handle AddBlocks for IDs > 255)
        short[] blocks = processBlockIds(schematic, blockIds);
        
        // Parse tile entities
        Map<BlockPosition, Map<String, Tag>> tileEntities = parseTileEntities(schematic);
        
        // Get offset if present
        int offsetX = getOptionalInt(schematic, "WEOffsetX", 0);
        int offsetY = getOptionalInt(schematic, "WEOffsetY", 0);
        int offsetZ = getOptionalInt(schematic, "WEOffsetZ", 0);
        
        return SchematicData.builder()
                .dimensions(width, height, length)
                .blocks(blocks)
                .blockData(blockData)
                .tileEntities(tileEntities)
                .offset(offsetX, offsetY, offsetZ)
                .build();
    }
    
    /**
     * Process block IDs, handling extended IDs via AddBlocks
     */
    private short[] processBlockIds(Map<String, Tag> schematic, byte[] blockIds) 
            throws DataException {
        
        short[] blocks = new short[blockIds.length];
        byte[] addBlocks = new byte[0];
        
        // Get AddBlocks if present (for block IDs > 255)
        if (schematic.containsKey("AddBlocks")) {
            addBlocks = getTag(schematic, "AddBlocks", ByteArrayTag.class).getValue();
        }
        
        // Process each block ID
        for (int index = 0; index < blockIds.length; index++) {
            if ((index >> 1) >= addBlocks.length) {
                blocks[index] = (short) (blockIds[index] & 0xFF);
            } else {
                if ((index & 1) == 0) {
                    blocks[index] = (short) (((addBlocks[index >> 1] & 0x0F) << 8) 
                            + (blockIds[index] & 0xFF));
                } else {
                    blocks[index] = (short) (((addBlocks[index >> 1] & 0xF0) << 4) 
                            + (blockIds[index] & 0xFF));
                }
            }
        }
        
        return blocks;
    }
    
    /**
     * Parse tile entities from schematic
     */
    private Map<BlockPosition, Map<String, Tag>> parseTileEntities(Map<String, Tag> schematic) 
            throws DataException {
        
        Map<BlockPosition, Map<String, Tag>> tileEntities = new HashMap<>();
        
        if (!schematic.containsKey("TileEntities")) {
            return tileEntities;
        }
        
        List<Tag> tileEntityList = getTag(schematic, "TileEntities", ListTag.class).getValue();
        
        for (Tag tag : tileEntityList) {
            if (!(tag instanceof CompoundTag)) {
                continue;
            }
            
            CompoundTag compound = (CompoundTag) tag;
            Map<String, Tag> values = compound.getValue();
            
            // Extract position
            int x = getIntFromTag(values, "x", 0);
            int y = getIntFromTag(values, "y", 0);
            int z = getIntFromTag(values, "z", 0);
            
            BlockPosition position = new BlockPosition(x, y, z);
            tileEntities.put(position, new HashMap<>(values));
        }
        
        return tileEntities;
    }
    
    /**
     * Get a tag from the map with type checking
     */
    private <T extends Tag> T getTag(Map<String, Tag> map, String key, Class<T> type) 
            throws DataException {
        
        if (!map.containsKey(key)) {
            throw new DataException("Missing required tag: " + key);
        }
        
        Tag tag = map.get(key);
        if (!type.isInstance(tag)) {
            throw new DataException("Tag '" + key + "' is not of expected type " 
                    + type.getSimpleName());
        }
        
        return type.cast(tag);
    }
    
    /**
     * Get optional integer value from schematic
     */
    private int getOptionalInt(Map<String, Tag> map, String key, int defaultValue) {
        if (!map.containsKey(key)) {
            return defaultValue;
        }
        
        Tag tag = map.get(key);
        if (tag instanceof IntTag) {
            return ((IntTag) tag).getValue();
        }
        
        return defaultValue;
    }
    
    /**
     * Extract integer from tag map
     */
    private int getIntFromTag(Map<String, Tag> map, String key, int defaultValue) {
        if (!map.containsKey(key)) {
            return defaultValue;
        }
        
        Tag tag = map.get(key);
        if (tag instanceof IntTag) {
            return ((IntTag) tag).getValue();
        }
        
        return defaultValue;
    }
}