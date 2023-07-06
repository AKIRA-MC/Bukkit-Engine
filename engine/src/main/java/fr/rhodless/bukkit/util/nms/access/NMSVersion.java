package fr.rhodless.bukkit.util.nms.access;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public enum NMSVersion {

    MC1_19(19, "1_19"),
    MC1_18(18, "1_18"),
    MC1_17(17, "1_17"),
    MC1_16(16, "1_16"),
    MC1_13(13, "1_13"),
    MC1_12(12, "1_12"),
    MC1_9(9, "1_9"),
    MC1_8(8, "1_8"),
    UNKNOWN(-1, "");

    private final int id;
    private final String version;

    NMSVersion(int id, String version) {
        this.id = id;
        this.version = version;
    }

    public int getId() {
        return id;
    }

    public String getVersion() {
        return version;
    }

    public boolean isAboveOrEqual(NMSVersion nmsVersion) {
        return ordinal() <= nmsVersion.ordinal();
    }

    public boolean isBelowOrEqual(NMSVersion nmsVersion) {
        return ordinal() >= nmsVersion.ordinal();
    }

    public static NMSVersion getByPackage(String packageVersion) {
        for (NMSVersion nmsVersion : values()) {
            if (packageVersion.startsWith("v" + nmsVersion.getVersion() + "_")) {
                return nmsVersion;
            }
        }
        return UNKNOWN;
    }
}
