package fr.akiramc.bukkit.util.schematics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.schematics.util.*;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.zip.GZIPInputStream;


public class Schematic {
    private File schematicFile;
    private Method nbtCreateTagMethod;
    private SchematicEvent defEvent = null;

    public Schematic(File file) {
        try {
            this.schematicFile = file;
            this.nbtCreateTagMethod = NBTBase.class.getDeclaredMethod("createTag", new Class[]{Byte.TYPE});
            this.nbtCreateTagMethod.setAccessible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Schematic(File file, SchematicEvent defEvent) {
        this(file);
        this.defEvent = defEvent;
    }

    public void paste(Location loc, boolean log) {
        this.paste(loc, log, new SchematicEvent() {
            @Override
            public BlockInfo onPaste(Location loc, BlockInfo info) {
                return info;
            }

            @Override
            public void onPasteEnd(Short width, Short length) {
            }

            @Override
            public void onFileNotFound() {
            }
        });
    }

    public void paste(Location loc, boolean log, SchematicEvent event) {
        BukkitAPI.getExecutorService().execute(() -> {
            try {
                long start = System.currentTimeMillis();
                if (log)
                    Bukkit.getLogger().info("Pasting " + schematicFile.getAbsolutePath() + "...");

                if (!schematicFile.exists()) {
                    event.onFileNotFound();
                    return;
                }

                NBTInputStream nbtStream = new NBTInputStream(
                        new GZIPInputStream(new FileInputStream(schematicFile)));


                NamedTag rootTag = nbtStream.readNamedTag();
                nbtStream.close();
                if (!rootTag.getName().equals("Schematic")) {
                    throw new DataException("Tag \"Schematic\" does not exist or is not first");
                }

                CompoundTag schematicTag = (CompoundTag) rootTag.getTag();

                // Check
                Map<String, Tag> schematic = schematicTag.getValue();
                if (!schematic.containsKey("Blocks")) {
                    throw new DataException("Schematic file is missing a \"Blocks\" tag");
                }

                // Get information
                short width = getChildTag(schematic, "Width", ShortTag.class).getValue();
                short length = getChildTag(schematic, "Length", ShortTag.class).getValue();
                short height = getChildTag(schematic, "Height", ShortTag.class).getValue();


                // Get blocks
                final byte[] blockId = getChildTag(schematic, "Blocks", ByteArrayTag.class).getValue();
                final byte[] blockData = getChildTag(schematic, "Data", ByteArrayTag.class).getValue();

                byte[] addId = new byte[0];
                short[] blocks = new short[blockId.length]; // Have to later combine IDs

                // We support 4096 block IDs using the same method as vanilla Minecraft, where
                // the highest 4 bits are stored in a separate byte array.
                if (schematic.containsKey("AddBlocks")) {
                    addId = getChildTag(schematic, "AddBlocks", ByteArrayTag.class).getValue();
                }

                // Combine the AddBlocks data with the first 8-bit block ID
                for (int index = 0; index < blockId.length; index++) {
                    if ((index >> 1) >= addId.length) { // No corresponding AddBlocks index
                        blocks[index] = (short) (blockId[index] & 0xFF);
                    } else {
                        if ((index & 1) == 0) {
                            blocks[index] = (short) (((addId[index >> 1] & 0x0F) << 8) + (blockId[index] & 0xFF));
                        } else {
                            blocks[index] = (short) (((addId[index >> 1] & 0xF0) << 4) + (blockId[index] & 0xFF));
                        }
                    }
                }

                List<Tag> tileEntities = getChildTag(schematic, "TileEntities", ListTag.class)
                        .getValue();
                Map<BlockPosition, Map<String, Tag>> tileEntitiesMap = new HashMap<>();

                for (Tag tag : tileEntities) {
                    if (!(tag instanceof CompoundTag)) {
                        continue;
                    }
                    CompoundTag t = (CompoundTag) tag;

                    int x = 0;
                    int y = 0;
                    int z = 0;

                    Map<String, Tag> values = new HashMap<>();

                    for (Map.Entry<String, Tag> entry : t.getValue().entrySet()) {
                        if (entry.getKey().equals("x")) {
                            if (entry.getValue() instanceof IntTag) {
                                x = ((IntTag) entry.getValue()).getValue();
                            }
                        } else if (entry.getKey().equals("y")) {
                            if (entry.getValue() instanceof IntTag) {
                                y = ((IntTag) entry.getValue()).getValue();
                            }
                        } else if (entry.getKey().equals("z")) {
                            if (entry.getValue() instanceof IntTag) {
                                z = ((IntTag) entry.getValue()).getValue();
                            }
                        }

                        values.put(entry.getKey(), entry.getValue());
                    }

                    BlockPosition vec = new BlockPosition(x, y, z);
                    tileEntitiesMap.put(vec, values);
                }

                if (log)
                    Bukkit.getLogger().info("Starting paste of " + (width * height * length) + " blocks");

                long lastLog = System.currentTimeMillis();

                for (int x = 0; x < width; ++x) {
                    for (int y = 0; y < height; ++y) {
                        for (int z = 0; z < length; ++z) {
                            int index = y * width * length + z * width + x;
                            BlockPosition pt = new BlockPosition(x, y, z);
                            Location l = new Location(loc.getWorld(), x + loc.getX(), y + loc.getY(), z + loc.getZ());
                            byte d = blockData[index];
                            Material m = Material.getMaterial(blocks[index]);

                            if (m == Material.AIR)
                                continue;

                            BlockInfo info = event.onPaste(l, new BlockInfo(m, d));

                            if (info != null) {
                                m = info.material;
                                d = info.data;
                            }

                            if (info.material == Material.AIR)
                                continue;

                            if (m == Material.SIGN || m == Material.SIGN_POST || m == Material.WALL_SIGN) {
                                Material finalM = m;
                                byte finalD = d;
                                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
                                    Block b = l.getBlock();
                                    b.setTypeIdAndData(finalM.getId(), finalD, false);
                                });
                            } else {
                                setBlockInNativeDataPalette(l.getWorld(), l.getBlockX(), l.getBlockY(), l.getBlockZ(), m.getId(), d);
                            }

                            if (tileEntitiesMap.containsKey(pt)) {
                                CraftWorld cw = ((CraftWorld) l.getWorld());
                                TileEntity tileEntity = cw.getHandle().getTileEntity(new BlockPosition(l.getX(), l.getY(), l.getZ()));
                                CompoundTag nativeTag = new CompoundTag(tileEntitiesMap.get(pt));

                                if (tileEntity != null) {
                                    NBTTagCompound tag = (NBTTagCompound) fromNative(nativeTag);
                                    tag.set("x", new NBTTagInt(l.getBlockX()));
                                    tag.set("y", new NBTTagInt(l.getBlockY()));
                                    tag.set("z", new NBTTagInt(l.getBlockZ()));
                                    tileEntity.a(tag);
                                }
                            }

                            if (log) {
                                if (System.currentTimeMillis() - lastLog > 10000) {
                                    float paste = (float) (x * height * length + y * length + z);
                                    float total = (float) (width * height * length);
                                    float progression = paste / total;
                                    int remaining = Math.round(((total - paste) / paste) * (System.currentTimeMillis() - start) / 1000);
                                    Bukkit.getLogger().info("Pasting : " + Math.round(100 * progression) + " % (" + remaining + " seconds remaining)");
                                    lastLog = System.currentTimeMillis();
                                }
                            }
                        }
                    }
                }

                if (log)
                    Bukkit.getLogger().info("Pasted successfully in " + (System.currentTimeMillis() - start) + " milliseconds.");

                event.onPasteEnd(width, length);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void setBlockInNativeDataPalette(org.bukkit.World world, int x, int y, int z, int blockId, byte data) {
        net.minecraft.server.v1_8_R3.World nmsWorld = ((CraftWorld) world).getHandle();
        net.minecraft.server.v1_8_R3.Chunk nmsChunk = nmsWorld.getChunkAt(x >> 4, z >> 4);
        IBlockData ibd = net.minecraft.server.v1_8_R3.Block.getByCombinedId(blockId + (data << 12));

        ChunkSection cs = nmsChunk.getSections()[y >> 4];
        if (cs == null) {
            cs = new ChunkSection(y >> 4 << 4, !nmsWorld.worldProvider.o());
            nmsChunk.getSections()[y >> 4] = cs;
        }

        cs.setType(x & 15, y & 15, z & 15, ibd);
        world.getNearbyEntities(new Location(world, x, y, z), 128, 128, 128).forEach(entity -> {
            if (entity instanceof Player player) {
                player.sendBlockChange(new Location(world, x, y, z), Material.getMaterial(blockId), data);
            }
        });
    }

    public Map<Material, List<Location>> search(Location loc, Collection<Material> types) {
        Map<Material, List<Location>> found = new HashMap<>();
        for (Material t : types) {
            found.put(t, new ArrayList<>());
        }

        paste(loc, false, new SchematicEvent() {
            @Override
            public BlockInfo onPaste(Location loc, BlockInfo info) {
                if (types.contains(info.material)) {
                    found.get(info.material).add(loc);
                }
                return new BlockInfo(Material.AIR, (byte) 0);
            }

            @Override
            public void onPasteEnd(Short width, Short length) {
            }

            @Override
            public void onFileNotFound() {
            }
        });

        return found;
    }

    /**
     * Get child tag of a NBT structure.
     *
     * @param items    The parent tag map
     * @param key      The name of the tag to get
     * @param expected The expected type of the tag
     * @return child tag cast to the expected type
     * @throws DataException if the tag does not exist or the tag is not of the
     *                       expected type
     */
    private <T extends Tag> T getChildTag(Map<String, Tag> items, String key, Class<T> expected) throws IllegalArgumentException {
        if (!items.containsKey(key)) {
            throw new IllegalArgumentException("Schematic file is missing a \"" + key + "\" tag");
        }
        Tag tag = items.get(key);
        if (!expected.isInstance(tag)) {
            throw new IllegalArgumentException(key + " tag is not of tag type " + expected.getName());
        }
        return expected.cast(tag);
    }

    private NBTBase fromNative(Tag foreign) {
        if (foreign == null) {
            return null;
        }
        if ((foreign instanceof CompoundTag)) {
            NBTTagCompound tag = new NBTTagCompound();
            for (Map.Entry<String, Tag> entry : ((CompoundTag) foreign).getValue().entrySet()) {
                tag.set((String) entry.getKey(), fromNative((Tag) entry.getValue()));
            }
            return tag;
        }
        if ((foreign instanceof ByteTag)) {
            return new NBTTagByte(((ByteTag) foreign).getValue().byteValue());
        }
        if ((foreign instanceof ByteArrayTag)) {
            return new NBTTagByteArray(((ByteArrayTag) foreign).getValue());
        }
        if ((foreign instanceof DoubleTag)) {
            return new NBTTagDouble(((DoubleTag) foreign).getValue().doubleValue());
        }
        if ((foreign instanceof FloatTag)) {
            return new NBTTagFloat(((FloatTag) foreign).getValue().floatValue());
        }
        if ((foreign instanceof IntTag)) {
            return new NBTTagInt(((IntTag) foreign).getValue().intValue());
        }
        if ((foreign instanceof IntArrayTag)) {
            return new NBTTagIntArray(((IntArrayTag) foreign).getValue());
        }
        if ((foreign instanceof ListTag)) {
            NBTTagList tag = new NBTTagList();
            ListTag foreignList = (ListTag) foreign;
            for (Tag t : foreignList.getValue()) {
                tag.add(fromNative(t));
            }
            return tag;
        }
        if ((foreign instanceof LongTag)) {
            return new NBTTagLong(((LongTag) foreign).getValue().longValue());
        }
        if ((foreign instanceof ShortTag)) {
            return new NBTTagShort(((ShortTag) foreign).getValue().shortValue());
        }
        if ((foreign instanceof StringTag)) {
            return new NBTTagString(((StringTag) foreign).getValue());
        }
        if ((foreign instanceof EndTag)) {
            try {
                return (NBTBase) this.nbtCreateTagMethod.invoke(null, new Object[]{Byte.valueOf((byte) 0)});
            } catch (Exception e) {
                return null;
            }
        }
        throw new IllegalArgumentException("Don't know how to make NMS " + foreign.getClass().getCanonicalName());
    }

    public static class SchematicEvent {
        public BlockInfo onPaste(Location loc, BlockInfo info) {
            return info;
        }

        public void onPasteEnd(Short width, Short length) {
        }

        public void onFileNotFound() {
        }
    }

    public static class BlockInfo {
        public Material material;
        public byte data;

        public BlockInfo(Material mat, byte data) {
            this.material = mat;
            this.data = data;
        }
    }
}
