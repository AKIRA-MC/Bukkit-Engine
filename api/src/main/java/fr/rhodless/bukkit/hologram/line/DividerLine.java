package fr.rhodless.bukkit.hologram.line;

import com.google.common.base.Strings;

/*
 * This file is part of UHC.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class DividerLine extends TextLine {

    public DividerLine(int length) {
        super(generateDivider(length));
    }

    public void setLength(int length) {
        super.setText(generateDivider(length));
    }

    @Override
    public void setText(String text) {
        throw new UnsupportedOperationException("Divider line text cannot be set");
    }

    /**
     * Create a new divider line with a default length of 14
     *
     * @return DividerLine
     */
    public static DividerLine createDefault() {
        return new DividerLine(14);
    }

    private static String generateDivider(int length) {
        StringBuilder builder = new StringBuilder("§8§m-|");
        builder.append(Strings.repeat("-", Math.max(0, length)));
        builder.append("|§8-");
        return builder.toString();
    }
}
