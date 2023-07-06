package fr.rhodless.bukkit.util.nms.access;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.IBlockData;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.v1_8_R3.util.ServerShutdownThread;

import java.lang.reflect.Field;
import java.util.Map;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class MiscAccess {
    public void registerCommand(Command command) {
        ((CraftServer) Bukkit.getServer()).getCommandMap().register(String.valueOf('\u0001'), command);
    }

    public void unregisterCommand(String name) {
        SimpleCommandMap commandMap = ((CraftServer) Bukkit.getServer()).getCommandMap();
        try {
            Field knownCommandsField = commandMap.getClass().getDeclaredField("knownCommands");
            knownCommandsField.setAccessible(true);
            Map<String, ?> knownCommands = (Map<String, ?>) knownCommandsField.get(commandMap);
            knownCommands.remove(name.toLowerCase().trim());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public void setBlockAt(World world, int x, int y, int z, int id, int data) {
        Chunk chunk = world.getChunkAt(x >> 4, z >> 4);
        net.minecraft.server.v1_8_R3.Chunk c = ((CraftChunk) chunk).getHandle();

        IBlockData blockData = CraftMagicNumbers.getBlock(id).fromLegacyData(data);
        c.a(new BlockPosition(x, y, z), blockData);
        ((CraftWorld) world).getHandle().notify(new BlockPosition(x, y, z));
    }

    public double[] getRecentTps() {
        // Legacy code
        double[] recentTps = {20.0, 20.0, 20.0};
        try {
            Object getHandle = Bukkit.getServer().getClass().getMethod("getServer").invoke(Bukkit.getServer());
            recentTps = (double[]) getHandle.getClass().getField("recentTps").get(getHandle);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return recentTps;
    }

    public void runServerShutdownThread() {
        new ServerShutdownThread(MinecraftServer.getServer()).start();
    }
}
