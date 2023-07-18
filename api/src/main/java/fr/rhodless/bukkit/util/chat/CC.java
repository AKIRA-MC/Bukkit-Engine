package fr.rhodless.bukkit.util.chat;

import org.apache.commons.lang.StringEscapeUtils;
import org.bukkit.ChatColor;

/*
 * This file is part of AKIRA.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class CC {
    public static final String UNICODE_VERTICAL_BAR = StringEscapeUtils.unescapeJava("┃");
    public static final String UNICODE_CAUTION = StringEscapeUtils.unescapeJava("⚠");
    public static final String UNICODE_ARROW_LEFT = StringEscapeUtils.unescapeJava("◀");
    public static final String UNICODE_ARROW_RIGHT = StringEscapeUtils.unescapeJava("▶");
    public static final String UNICODE_ARROWS_LEFT = StringEscapeUtils.unescapeJava("«");
    public static final String UNICODE_ARROWS_RIGHT = StringEscapeUtils.unescapeJava("»");
    public static final String UNICODE_HEART = StringEscapeUtils.unescapeJava("❤");
    public static final String PREFIX = StringEscapeUtils.unescapeJava("§7§l┃§f ");
    public static final String UNICODE_NICE_CHAR = "●";
    public static final String CLICK_ME = "§6§l» §eCliquez-ici pour y accéder";

    public static String error(String s) {
        return "§4§l┃§c " + s;
    }

    public static String prefix(String s) {
        return PREFIX + "§f" + s;
    }

    public static String stripColor(String message) {
        return ChatColor.stripColor(message);
    }
}
