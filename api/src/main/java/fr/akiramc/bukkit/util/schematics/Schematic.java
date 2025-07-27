package fr.akiramc.bukkit.util.schematics;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.schematics.util.*;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.zip.GZIPInputStream;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange.EncodedBlock;

public class Schematic {
    private File schematicFile;
    private Method nbtCreateTagMethod;
    private boolean async;
    private boolean offset;
    private boolean unloadChunks;

    public Schematic(File file) {
        this(file, true, false, false);
    }

    public Schematic(File file, boolean async) {
        this(file, async, false, false);
    }

    public Schematic(File file, boolean async, boolean offset) {
        this(file, async, offset, false);
    }

    public Schematic(File file, boolean async, boolean offset, boolean unloadChunks) {
        this.schematicFile = file;
        try {
            this.nbtCreateTagMethod = NBTBase.class.getDeclaredMethod("createTag", Byte.TYPE);
        } catch (Exception e) {
            throw new UnsupportedOperationException("Failed to get NBTBase.createTag method", e);
        }
        this.nbtCreateTagMethod.setAccessible(true);
        this.async = async;
        this.offset = offset;
        this.unloadChunks = unloadChunks;
    }

    public void paste(Location loc, boolean log) {
        this.paste(loc, log, new SchematicEvent());
    }

    public void paste(Location loc, boolean log, SchematicEvent event) {
        if (async) {
            BukkitAPI.getExecutorService().execute(() -> {
                try {
                    pasteBlocks(loc, log, event, async);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } else {
            try {
                pasteBlocks(loc, log, event, false);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void pasteBlocks(Location loc, boolean log, SchematicEvent event, boolean async) throws DataException, IOException {
        long start = System.currentTimeMillis();
        if (log) {
            Bukkit.getLogger().info("Pasting " + schematicFile.getAbsolutePath() + "...");
        }

        if (!schematicFile.exists()) {
            event.onFileNotFound();
            return;
        }

        NBTInputStream nbtStream = new NBTInputStream(new GZIPInputStream(new FileInputStream(schematicFile)));
        NamedTag rootTag = nbtStream.readNamedTag();
        nbtStream.close();
        if (!rootTag.getName().equals("Schematic")) {
            throw new DataException("Tag \"Schematic\" does not exist or is not first");
        }

        CompoundTag schematicTag = (CompoundTag) rootTag.getTag();

        Map<String, Tag> schematic = schematicTag.getValue();
        if (!schematic.containsKey("Blocks")) {
            throw new DataException("Schematic file is missing a \"Blocks\" tag");
        }

        short width = getChildTag(schematic, "Width", ShortTag.class).getValue();
        short length = getChildTag(schematic, "Length", ShortTag.class).getValue();
        short height = getChildTag(schematic, "Height", ShortTag.class).getValue();

        Location pasteLocation = loc.clone();
        if (offset) {
            int offsetX = 0, offsetY = 0, offsetZ = 0;
            if (schematic.containsKey("WEOffsetX")) {
                offsetX = getChildTag(schematic, "WEOffsetX", IntTag.class).getValue();
            }
            if (schematic.containsKey("WEOffsetY")) {
                offsetY = getChildTag(schematic, "WEOffsetY", IntTag.class).getValue();
            }
            if (schematic.containsKey("WEOffsetZ")) {
                offsetZ = getChildTag(schematic, "WEOffsetZ", IntTag.class).getValue();
            }

            pasteLocation.add(offsetX, offsetY, offsetZ);

            if (log) {
                Bukkit.getLogger().info("Applying offset: X=" + offsetX + ", Y=" + offsetY + ", Z=" + offsetZ);
            }
        }

        final byte[] blockId = getChildTag(schematic, "Blocks", ByteArrayTag.class).getValue();
        final byte[] blockData = getChildTag(schematic, "Data", ByteArrayTag.class).getValue();

        byte[] addId = new byte[0];
        short[] blocks = new short[blockId.length];

        if (schematic.containsKey("AddBlocks")) {
            addId = getChildTag(schematic, "AddBlocks", ByteArrayTag.class).getValue();
        }

        for (int index = 0; index < blockId.length; index++) {
            if ((index >> 1) >= addId.length) {
                blocks[index] = (short) (blockId[index] & 0xFF);
            } else {
                if ((index & 1) == 0) {
                    blocks[index] = (short) (((addId[index >> 1] & 0x0F) << 8) + (blockId[index] & 0xFF));
                } else {
                    blocks[index] = (short) (((addId[index >> 1] & 0xF0) << 4) + (blockId[index] & 0xFF));
                }
            }
        }

        List<Tag> tileEntities = getChildTag(schematic, "TileEntities", ListTag.class).getValue();
        Map<BlockPosition, Map<String, Tag>> tileEntitiesMap = new HashMap<>();

        for (Tag tag : tileEntities) {
            if (!(tag instanceof CompoundTag t)) {
                continue;
            }

            int x = 0;
            int y = 0;
            int z = 0;

            Map<String, Tag> values = new HashMap<>();
            for (Map.Entry<String, Tag> entry : t.getValue().entrySet()) {
                if (entry.getKey().equals("x") || entry.getKey().equals("y") || entry.getKey().equals("z")) {
                    if (entry.getValue() instanceof IntTag intTag) {
                        switch (entry.getKey()) {
                            case "x" -> x = intTag.getValue();
                            case "y" -> y = intTag.getValue();
                            case "z" -> z = intTag.getValue();
                        }
                    }
                }

                values.put(entry.getKey(), entry.getValue());
            }

            BlockPosition vec = new BlockPosition(x, y, z);
            tileEntitiesMap.put(vec, values);
        }

        if (log) {
            Bukkit.getLogger().info("Starting paste of " + (width * height * length) + " blocks");
        }

        Map<Vector3i, List<EncodedBlock>> encodedBlocks = new HashMap<>();
        List<Object[]> tileEntitiesPending = new ArrayList<>();

        Listener tempListener;
        Set<Vector3i> preChunks = new HashSet<>();
        if (async) {
            int startX = (int) pasteLocation.getX();
            int endX = (int) (pasteLocation.getX() + width - 1);
            int startZ = (int) pasteLocation.getZ();
            int endZ = (int) (pasteLocation.getZ() + length - 1);

            for (int x = startX; x <= endX; x++) {
                for (int z = startZ; z <= endZ; z++) {
                    int chunkX = x >> 4;
                    int chunkZ = z >> 4;

                    preChunks.add(new Vector3i(chunkX, 0, chunkZ));
                }
            }

            List<Vector3i> chunkQueue = new ArrayList<>(preChunks);
            final int chunksPerTick = 5;

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (chunkQueue.isEmpty()) {
                        this.cancel();
                        return;
                    }

                    for (int i = 0; i < chunksPerTick && !chunkQueue.isEmpty(); i++) {
                        Vector3i chunkPosition = chunkQueue.remove(0);
                        pasteLocation.getWorld().loadChunk(chunkPosition.getX(), chunkPosition.getZ(), true);
                    }
                }
            }.runTaskTimer(BukkitAPI.getPlugin(), 0L, 1L);

            tempListener = new Listener() {
                @EventHandler
                public void onChunkUnload(ChunkUnloadEvent event) {
                    Chunk chunk = event.getChunk();
                    if (preChunks.contains(new Vector3i(chunk.getX(), 0, chunk.getZ()))) {
                        event.setCancelled(true);
                    }
                }
            };
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> Bukkit.getPluginManager().registerEvents(tempListener, BukkitAPI.getPlugin()));

            long time = System.currentTimeMillis();
            boolean finished = false;
            while (!finished) {
                finished = true;
                for (Vector3i chunkPosition : preChunks) {
                    if (!pasteLocation.getWorld().isChunkLoaded(chunkPosition.getX(), chunkPosition.getZ())) {
                        finished = false;
                        break;
                    }
                }
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            if (log) {
                Bukkit.getLogger().info("All chunks loaded in " + (System.currentTimeMillis() - time) + " milliseconds.");
            }
        } else {
            tempListener = null;
        }

        long lastLog = System.currentTimeMillis();
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                for (int z = 0; z < length; ++z) {
                    int index = y * width * length + z * width + x;
                    BlockPosition blockPosition = new BlockPosition(x, y, z);
                    Location location = new Location(pasteLocation.getWorld(),
                            x + pasteLocation.getX(),
                            y + pasteLocation.getY(),
                            z + pasteLocation.getZ());
                    byte data = blockData[index];
                    Material material = Material.getMaterial(blocks[index]);

                    BlockInfo info = event.onPaste(location, new BlockInfo(material, data));
                    if (info != null) {
                        material = info.material;
                        data = info.data;
                    }

                    if (info != null && info.material == Material.AIR && info.data == 0) {
                        continue;
                    }

                    if (info != null && info.material == Material.AIR && info.data == 1) {
                        info.data = 0;
                    }

                    if (material == null) {
                        continue;
                    }

                    boolean isSpecialBlock = material == Material.SIGN || material == Material.WALL_SIGN ||
                            material == Material.SKULL || material == Material.COMMAND ||
                            material == Material.BANNER || material == Material.FLOWER_POT ||
                            material.name().contains("HEAD");

                    if (!async) {
                        Material finalM = material;
                        byte finalD = data;
                        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
                            Block b = location.getBlock();
                            b.setTypeIdAndData(finalM.getId(), finalD, false);

                            if (tileEntitiesMap.containsKey(blockPosition)) {
                                CraftWorld cw = ((CraftWorld) location.getWorld());
                                TileEntity tileEntity = cw.getHandle().getTileEntity(new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                                if (tileEntity != null) {
                                    CompoundTag nativeTag = new CompoundTag(tileEntitiesMap.get(blockPosition));
                                    NBTTagCompound tag = (NBTTagCompound) fromNative(nativeTag);
                                    tag.set("x", new NBTTagInt(location.getBlockX()));
                                    tag.set("y", new NBTTagInt(location.getBlockY()));
                                    tag.set("z", new NBTTagInt(location.getBlockZ()));
                                    tileEntity.a(tag);
                                }
                            }
                        });
                    } else {
                        if (!isSpecialBlock) {
                            BlockUtils.setBlockInNativeDataPalette(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ(), material.getId(), data);

                            Vector3i chunkPosition = new Vector3i(location.getBlockX() >> 4, 0, location.getBlockZ() >> 4);
                            List<EncodedBlock> list = encodedBlocks.getOrDefault(chunkPosition, new ArrayList<>());
                            int globalId = (material.getId() << 4) | (data & 15);
                            list.add(new EncodedBlock(globalId, location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                            encodedBlocks.put(chunkPosition, list);
                        } else {
                            Object[] specialBlockData = new Object[5];
                            specialBlockData[0] = location;
                            specialBlockData[1] = material;
                            specialBlockData[2] = data;
                            specialBlockData[3] = blockPosition;
                            specialBlockData[4] = (tileEntitiesMap.containsKey(blockPosition)) ? tileEntitiesMap.get(blockPosition) : null;
                            tileEntitiesPending.add(specialBlockData);
                        }
                    }

                    if (tileEntitiesMap.containsKey(blockPosition) && !isSpecialBlock) {
                        Object[] tileEntityData = new Object[3];
                        tileEntityData[0] = location;
                        tileEntityData[1] = tileEntitiesMap.get(blockPosition);
                        tileEntityData[2] = blockPosition;
                        tileEntitiesPending.add(tileEntityData);
                    }

                    if (log && System.currentTimeMillis() - lastLog > 10000) {
                        float paste = (float) (x * height * length + y * length + z);
                        float total = (float) (width * height * length);
                        float progression = paste / total;
                        int remaining = Math.round(((total - paste) / paste) * (System.currentTimeMillis() - start) / 1000);
                        Bukkit.getLogger().info("Pasting : " + Math.round(100 * progression) + " % " +
                                "(" + remaining + " seconds remaining)");
                        lastLog = System.currentTimeMillis();
                    }
                }
            }
        }

        for (Map.Entry<Vector3i, List<EncodedBlock>> entry : encodedBlocks.entrySet()) {
            Vector3i chunkPosition = entry.getKey();
            EncodedBlock[] encodedBlockList = entry.getValue().toArray(new EncodedBlock[0]);

            Chunk chunk = pasteLocation.getWorld().getChunkAt(chunkPosition.getX(), chunkPosition.getZ());
            ((CraftChunk) chunk).getHandle().initLighting();
            WrapperPlayServerMultiBlockChange packet = new WrapperPlayServerMultiBlockChange(chunkPosition, false, encodedBlockList);
            BlockUtils.getPlayersChunkMap(pasteLocation).forEach(player -> PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet));
        }

        if (async && !tileEntitiesPending.isEmpty()) {
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> {
                for (Object[] specialData : tileEntitiesPending) {
                    Location location = (Location) specialData[0];

                    if (specialData.length == 5) {
                        Material material = (Material) specialData[1];
                        byte data = (byte) specialData[2];
                        BlockPosition blockPosition = (BlockPosition) specialData[3];
                        Map<String, Tag> tileData = (Map<String, Tag>) specialData[4];

                        Block block = location.getBlock();
                        block.setTypeIdAndData(material.getId(), data, false);

                        if (tileData != null) {
                            CraftWorld cw = ((CraftWorld) location.getWorld());
                            TileEntity tileEntity = cw.getHandle().getTileEntity(new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                            if (tileEntity != null) {
                                CompoundTag nativeTag = new CompoundTag(tileData);
                                NBTTagCompound tag = (NBTTagCompound) fromNative(nativeTag);
                                tag.set("x", new NBTTagInt(location.getBlockX()));
                                tag.set("y", new NBTTagInt(location.getBlockY()));
                                tag.set("z", new NBTTagInt(location.getBlockZ()));
                                tileEntity.a(tag);
                            }
                        }
                    } else if (specialData.length == 3) {
                        Map<String, Tag> tileData = (Map<String, Tag>) specialData[1];
                        BlockPosition blockPosition = (BlockPosition) specialData[2];

                        CraftWorld cw = ((CraftWorld) location.getWorld());
                        TileEntity tileEntity = cw.getHandle().getTileEntity(new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
                        if (tileEntity != null) {
                            CompoundTag nativeTag = new CompoundTag(tileData);
                            NBTTagCompound tag = (NBTTagCompound) fromNative(nativeTag);
                            tag.set("x", new NBTTagInt(location.getBlockX()));
                            tag.set("y", new NBTTagInt(location.getBlockY()));
                            tag.set("z", new NBTTagInt(location.getBlockZ()));
                            tileEntity.a(tag);
                        }
                    }
                }
            });
        }

        if (log) {
            Bukkit.getLogger().info("Pasted successfully in " + (System.currentTimeMillis() - start) + " milliseconds.");
        }

        if (async && tempListener != null && unloadChunks) {
            for (Vector3i preChunk : preChunks) {
                pasteLocation.getWorld().unloadChunk(preChunk.getX(), preChunk.getZ(), true, false, true);
            }

            HandlerList.unregisterAll(tempListener);
        }
        event.onPasteEnd(width, length);
    }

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
                tag.set(entry.getKey(), fromNative(entry.getValue()));
            }
            return tag;
        }
        if ((foreign instanceof ByteTag)) {
            return new NBTTagByte(((ByteTag) foreign).getValue());
        }
        if ((foreign instanceof ByteArrayTag)) {
            return new NBTTagByteArray(((ByteArrayTag) foreign).getValue());
        }
        if ((foreign instanceof DoubleTag)) {
            return new NBTTagDouble(((DoubleTag) foreign).getValue());
        }
        if ((foreign instanceof FloatTag)) {
            return new NBTTagFloat(((FloatTag) foreign).getValue());
        }
        if ((foreign instanceof IntTag)) {
            return new NBTTagInt(((IntTag) foreign).getValue());
        }
        if ((foreign instanceof IntArrayTag)) {
            return new NBTTagIntArray(((IntArrayTag) foreign).getValue());
        }
        if ((foreign instanceof ListTag foreignList)) {
            NBTTagList tag = new NBTTagList();
            for (Tag t : foreignList.getValue()) {
                tag.add(fromNative(t));
            }
            return tag;
        }
        if ((foreign instanceof LongTag)) {
            return new NBTTagLong(((LongTag) foreign).getValue());
        }
        if ((foreign instanceof ShortTag)) {
            return new NBTTagShort(((ShortTag) foreign).getValue());
        }
        if ((foreign instanceof StringTag)) {
            return new NBTTagString(((StringTag) foreign).getValue());
        }
        if ((foreign instanceof EndTag)) {
            try {
                return (NBTBase) this.nbtCreateTagMethod.invoke(null, new Object[]{(byte) 0});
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