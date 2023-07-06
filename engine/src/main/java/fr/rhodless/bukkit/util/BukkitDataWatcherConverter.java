package fr.rhodless.bukkit.util;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.util.reflection.Reflection;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/*
 * This file is part of Akira.
 *
 * Copyright © 2022, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BukkitDataWatcherConverter {

    private static Field DATA_WATCHER_FIELD;
    private static Method DATA_WATCHER_WRITE_METHOD;
    private static Constructor<?> PACKET_DATA_SERIALIZER_CONSTRUCTOR;

    public static List<EntityData> convert(@NotNull Entity entity) {
        if (DATA_WATCHER_FIELD == null) {
            Class<?> entityClass = SpigotReflectionUtil.NMS_ENTITY_CLASS;

            Class<?> dataWatcherClass = SpigotReflectionUtil.getServerClass("network.syncher.DataWatcher", "DataWatcher");
            if (dataWatcherClass == null) {
                dataWatcherClass = SpigotReflectionUtil.getServerClass("network.syncher.SynchedEntityData", "DataWatcher");
            }

            Class<?> packetDataSerializerClass = SpigotReflectionUtil.NMS_PACKET_DATA_SERIALIZER_CLASS;
            try {
                PACKET_DATA_SERIALIZER_CONSTRUCTOR = packetDataSerializerClass.getConstructor(SpigotReflectionUtil.BYTE_BUF_CLASS);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }

            DATA_WATCHER_FIELD = Reflection.getField(entityClass, dataWatcherClass, 0, true);
            DATA_WATCHER_WRITE_METHOD = Reflection.getMethod(dataWatcherClass, void.class, 0, packetDataSerializerClass);
        }

        try {
            Object handle = SpigotReflectionUtil.getNMSEntity(entity);
            Object dataWatcher = DATA_WATCHER_FIELD.get(handle);

            Object byteBuf = PacketEvents.getAPI().getNettyManager().getByteBufAllocationOperator().buffer();
            Object packetDataSerializer = PACKET_DATA_SERIALIZER_CONSTRUCTOR.newInstance(byteBuf);

            DATA_WATCHER_WRITE_METHOD.invoke(dataWatcher, packetDataSerializer);

            PacketWrapper<?> packetWrapper = PacketWrapper.createUniversalPacketWrapper(byteBuf);
            return packetWrapper.readEntityMetadata();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
