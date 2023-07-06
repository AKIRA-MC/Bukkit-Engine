package fr.rhodless.bukkit.util.nms.access;

import org.bukkit.Bukkit;

import java.util.logging.Logger;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class NMS {
    private static NMSVersion version;
    private static PlayerAccess playerAccess;
    private static EntityAccess entityAccess;
    private static ItemAccess itemAccess;
    private static MiscAccess miscAccess;
    private static ProtocolAccess protocolAccess;

    public static void init(Logger logger) {
        if (version != null) {
            throw new IllegalStateException();
        }

        version = getNmsVersion();

        logger.info("[NativeNMS] Register version " + version);

        playerAccess = new PlayerAccess();
        entityAccess = new EntityAccess();
        itemAccess = new ItemAccess();
        miscAccess = new MiscAccess();
        protocolAccess = new ProtocolAccess();
        protocolAccess.init();
    }

    private static NMSVersion getNmsVersion() {
        String packageVersion = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        return NMSVersion.getByPackage(packageVersion);
    }

    public static NMSVersion getVersion() {
        return version;
    }

    public static EntityAccess getEntityAccess() {
        return entityAccess;
    }

    public static ItemAccess getItemAccess() {
        return itemAccess;
    }

    public static MiscAccess getMiscAccess() {
        return miscAccess;
    }

    public static ProtocolAccess getProtocolAccess() {
        return protocolAccess;
    }

    public static PlayerAccess getPlayerAccess() {
        return playerAccess;
    }
}
