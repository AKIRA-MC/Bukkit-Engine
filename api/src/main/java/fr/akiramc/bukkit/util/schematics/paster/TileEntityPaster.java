package fr.akiramc.bukkit.util.schematics.paster;

import fr.akiramc.bukkit.util.schematics.paster.BlockPaster.TileEntityData;
import fr.akiramc.bukkit.util.schematics.util.*;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles tile entity placement for schematics
 */
public class TileEntityPaster {
    
    private static final Logger LOGGER = Logger.getLogger(TileEntityPaster.class.getName());
    
    private final Location origin;
    private final Method nbtCreateTagMethod;
    
    public TileEntityPaster(Location origin) {
        this.origin = origin;
        this.nbtCreateTagMethod = initializeNBTMethod();
    }
    
    /**
     * Initialize NBT reflection method
     */
    private Method initializeNBTMethod() {
        try {
            Method method = NBTBase.class.getDeclaredMethod("createTag", Byte.TYPE);
            method.setAccessible(true);
            return method;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize NBT method", e);
            throw new RuntimeException("Failed to initialize NBT method", e);
        }
    }
    
    /**
     * Paste all tile entities
     */
    public void pasteTileEntities(List<TileEntityData> tileEntities) {
        if (tileEntities.isEmpty()) {
            return;
        }
        
        int processed = 0;
        int failed = 0;
        
        for (TileEntityData data : tileEntities) {
            try {
                if (data.isSpecialBlock) {
                    pasteSpecialBlock(data);
                } else {
                    pasteTileEntity(data);
                }
                processed++;
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to paste tile entity at " + 
                          formatLocation(data.location), e);
                failed++;
            }
        }
        
        if (processed > 0 || failed > 0) {
            LOGGER.info(String.format("Processed %d tile entities (%d failed)", 
                       processed, failed));
        }
    }
    
    /**
     * Paste a special block (signs, skulls, etc.)
     */
    private void pasteSpecialBlock(TileEntityData data) {
        // Set the block type first
        Block block = data.location.getBlock();
        block.setTypeIdAndData(data.material.getId(), data.data, false);
        
        // Apply tile entity data if present
        if (data.tileData != null && !data.tileData.isEmpty()) {
            applyTileEntityData(data.location, data.tileData);
        }
    }
    
    /**
     * Paste a regular tile entity
     */
    private void pasteTileEntity(TileEntityData data) {
        if (data.tileData == null || data.tileData.isEmpty()) {
            return;
        }
        
        applyTileEntityData(data.location, data.tileData);
    }
    
    /**
     * Apply tile entity data to a block
     */
    private void applyTileEntityData(Location location, Map<String, Tag> tileData) {
        CraftWorld craftWorld = (CraftWorld) location.getWorld();
        BlockPosition blockPos = new BlockPosition(
            location.getBlockX(),
            location.getBlockY(),
            location.getBlockZ()
        );
        
        TileEntity tileEntity = craftWorld.getHandle().getTileEntity(blockPos);
        if (tileEntity == null) {
            LOGGER.warning("No tile entity found at " + formatLocation(location));
            return;
        }
        
        try {
            // Convert to NMS NBT
            CompoundTag compoundTag = new CompoundTag(tileData);
            NBTTagCompound nbtCompound = (NBTTagCompound) fromNative(compoundTag);
            
            // Update position to world coordinates
            nbtCompound.set("x", new NBTTagInt(location.getBlockX()));
            nbtCompound.set("y", new NBTTagInt(location.getBlockY()));
            nbtCompound.set("z", new NBTTagInt(location.getBlockZ()));
            
            // Apply to tile entity
            tileEntity.a(nbtCompound);
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to apply tile entity data", e);
        }
    }
    
    /**
     * Convert from our Tag system to NMS NBT
     */
    private NBTBase fromNative(Tag tag) {
        if (tag == null) {
            return null;
        }
        
        try {
            if (tag instanceof CompoundTag) {
                NBTTagCompound compound = new NBTTagCompound();
                for (Map.Entry<String, Tag> entry : ((CompoundTag) tag).getValue().entrySet()) {
                    compound.set(entry.getKey(), fromNative(entry.getValue()));
                }
                return compound;
            } else if (tag instanceof ByteTag) {
                return new NBTTagByte(((ByteTag) tag).getValue());
            } else if (tag instanceof ByteArrayTag) {
                return new NBTTagByteArray(((ByteArrayTag) tag).getValue());
            } else if (tag instanceof DoubleTag) {
                return new NBTTagDouble(((DoubleTag) tag).getValue());
            } else if (tag instanceof FloatTag) {
                return new NBTTagFloat(((FloatTag) tag).getValue());
            } else if (tag instanceof IntTag) {
                return new NBTTagInt(((IntTag) tag).getValue());
            } else if (tag instanceof IntArrayTag) {
                return new NBTTagIntArray(((IntArrayTag) tag).getValue());
            } else if (tag instanceof ListTag) {
                NBTTagList list = new NBTTagList();
                for (Tag item : ((ListTag) tag).getValue()) {
                    list.add(fromNative(item));
                }
                return list;
            } else if (tag instanceof LongTag) {
                return new NBTTagLong(((LongTag) tag).getValue());
            } else if (tag instanceof ShortTag) {
                return new NBTTagShort(((ShortTag) tag).getValue());
            } else if (tag instanceof StringTag) {
                return new NBTTagString(((StringTag) tag).getValue());
            } else if (tag instanceof EndTag) {
                return (NBTBase) nbtCreateTagMethod.invoke(null, (byte) 0);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to convert tag: " + tag.getClass().getName(), e);
        }
        
        throw new IllegalArgumentException("Unknown tag type: " + tag.getClass().getName());
    }
    
    /**
     * Format location for logging
     */
    private String formatLocation(Location loc) {
        return String.format("(%d, %d, %d)",
            loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }
}