package fr.akiramc.bukkit.util.schematics.data;

import net.minecraft.server.v1_8_R3.BlockPosition;
import fr.akiramc.bukkit.util.schematics.util.Tag;

import java.util.List;
import java.util.Map;

/**
 * Container for parsed schematic data
 */
public class SchematicData {
    
    private final short width;
    private final short height;
    private final short length;
    private final short[] blocks;
    private final byte[] blockData;
    private final Map<BlockPosition, Map<String, Tag>> tileEntities;
    private final int offsetX;
    private final int offsetY;
    private final int offsetZ;
    
    public SchematicData(Builder builder) {
        this.width = builder.width;
        this.height = builder.height;
        this.length = builder.length;
        this.blocks = builder.blocks;
        this.blockData = builder.blockData;
        this.tileEntities = builder.tileEntities;
        this.offsetX = builder.offsetX;
        this.offsetY = builder.offsetY;
        this.offsetZ = builder.offsetZ;
    }
    
    // Getters
    public short getWidth() {
        return width;
    }
    
    public short getHeight() {
        return height;
    }
    
    public short getLength() {
        return length;
    }
    
    public short[] getBlocks() {
        return blocks;
    }
    
    public byte[] getBlockData() {
        return blockData;
    }
    
    public Map<BlockPosition, Map<String, Tag>> getTileEntities() {
        return tileEntities;
    }
    
    public int getOffsetX() {
        return offsetX;
    }
    
    public int getOffsetY() {
        return offsetY;
    }
    
    public int getOffsetZ() {
        return offsetZ;
    }
    
    public boolean hasOffset() {
        return offsetX != 0 || offsetY != 0 || offsetZ != 0;
    }
    
    public int getTotalBlocks() {
        return width * height * length;
    }
    
    /**
     * Get block ID at specific coordinates
     */
    public short getBlockAt(int x, int y, int z) {
        int index = y * width * length + z * width + x;
        return blocks[index];
    }
    
    /**
     * Get block data at specific coordinates
     */
    public byte getDataAt(int x, int y, int z) {
        int index = y * width * length + z * width + x;
        return blockData[index];
    }
    
    /**
     * Check if position has tile entity
     */
    public boolean hasTileEntity(BlockPosition pos) {
        return tileEntities.containsKey(pos);
    }
    
    /**
     * Get tile entity data at position
     */
    public Map<String, Tag> getTileEntity(BlockPosition pos) {
        return tileEntities.get(pos);
    }
    
    // Builder
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private short width;
        private short height;
        private short length;
        private short[] blocks;
        private byte[] blockData;
        private Map<BlockPosition, Map<String, Tag>> tileEntities;
        private int offsetX = 0;
        private int offsetY = 0;
        private int offsetZ = 0;
        
        public Builder dimensions(short width, short height, short length) {
            this.width = width;
            this.height = height;
            this.length = length;
            return this;
        }
        
        public Builder blocks(short[] blocks) {
            this.blocks = blocks;
            return this;
        }
        
        public Builder blockData(byte[] blockData) {
            this.blockData = blockData;
            return this;
        }
        
        public Builder tileEntities(Map<BlockPosition, Map<String, Tag>> tileEntities) {
            this.tileEntities = tileEntities;
            return this;
        }
        
        public Builder offset(int x, int y, int z) {
            this.offsetX = x;
            this.offsetY = y;
            this.offsetZ = z;
            return this;
        }
        
        public SchematicData build() {
            return new SchematicData(this);
        }
    }
}