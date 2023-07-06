package fr.rhodless.bukkit.util.nms.access;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.google.common.collect.Multimap;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import io.netty.buffer.Unpooled;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.Consumer;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class PlayerAccess {

    private static final Method propertyMapDelegateMethod;

    static {
        try {
            propertyMapDelegateMethod = PropertyMap.class.getDeclaredMethod("delegate");
            propertyMapDelegateMethod.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private EntityPlayer getNmsPlayer(Player player) {
        return ((CraftPlayer) player).getHandle();
    }

    public Multimap<String, Property> getProfileProperties(Player player) {
        try {
            EntityPlayer nmsPlayer = getNmsPlayer(player);
            return (Multimap<String, Property>) propertyMapDelegateMethod.invoke(nmsPlayer.getProfile().getProperties(), new Object[0]);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendPacket(Player player, PacketWrapper<?> packet) {
        PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
    }

    public void decreaseNoDamageTicks(Player player) {
        EntityPlayer nmsPlayer = getNmsPlayer(player);
        if (nmsPlayer.noDamageTicks > 0) {
            --nmsPlayer.noDamageTicks;
        }
    }

    public int getPing(Player player) {
        EntityPlayer nmsPlayer = getNmsPlayer(player);
        return nmsPlayer.ping;
    }

    public void sendBlockChange(Player player, Block... blocks) {
        World world = getNmsPlayer(player).getWorld();
        for (Block block : blocks) {
            BlockPosition bPos = new BlockPosition(block.getX(), block.getY(), block.getZ());
            if (world.isLoaded(bPos)) {
                getNmsPlayer(player).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bPos));
            }
        }
    }

    public void sendCustomPayload(Player player, String channel, Consumer<PacketDataSerializer> writer) {
        PacketDataSerializer buf = new PacketDataSerializer(Unpooled.buffer());
        writer.accept(buf);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(new PacketPlayOutCustomPayload(channel, buf));
    }
}
