package fr.akiramc.bukkit.util.schematics.event;

import org.bukkit.Material;

/**
 * Represents block information for schematic operations
 */
public class BlockInfo {
    
    public Material material;
    public byte data;
    
    /**
     * Create new block info
     * 
     * @param material The block material
     * @param data The block data value
     */
    public BlockInfo(Material material, byte data) {
        this.material = material;
        this.data = data;
    }
    
    /**
     * Create a copy of this block info
     */
    public BlockInfo copy() {
        return new BlockInfo(material, data);
    }
    
    /**
     * Check if this represents an air block
     */
    public boolean isAir() {
        return material == Material.AIR;
    }
    
    /**
     * Check if this block has data
     */
    public boolean hasData() {
        return data != 0;
    }
    
    @Override
    public String toString() {
        return String.format("BlockInfo{material=%s, data=%d}", material, data);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        BlockInfo other = (BlockInfo) obj;
        return material == other.material && data == other.data;
    }
    
    @Override
    public int hashCode() {
        int result = material != null ? material.hashCode() : 0;
        result = 31 * result + (int) data;
        return result;
    }
}