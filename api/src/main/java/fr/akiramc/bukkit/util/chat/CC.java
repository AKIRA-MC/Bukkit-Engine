package fr.akiramc.bukkit.util.chat;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang.StringEscapeUtils;
import org.bukkit.ChatColor;

public class CC {
    public static final String UNICODE_VERTICAL_BAR = StringEscapeUtils.unescapeJava("┃");
    public static final String UNICODE_CAUTION = StringEscapeUtils.unescapeJava("⚠");
    public static final String UNICODE_ARROW_LEFT = StringEscapeUtils.unescapeJava("◀");
    public static final String UNICODE_ARROW_RIGHT = StringEscapeUtils.unescapeJava("▶");
    public static final String UNICODE_ARROWS_LEFT = StringEscapeUtils.unescapeJava("«");
    public static final String UNICODE_ARROWS_RIGHT = StringEscapeUtils.unescapeJava("»");
    public static final String UNICODE_HEART = StringEscapeUtils.unescapeJava("❤");
    public static final String PREFIX = StringEscapeUtils.unescapeJava("§8§l┃§f ");
    public static final String UNICODE_NICE_CHAR = "●";
    public static final String CLICK_ME = "§f§l» §eCliquez-ici pour y accéder";

    public static String error(String s) {
        return "§4§l┃§c " + s;
    }

    public static String usage(String base, String params) {
        return CC.prefix("Merci d'utiliser §6/§e" + base + " §7" + params);
    }

    public static String prefix(String s) {
        return PREFIX + "§f" + s;
    }

    public static String stripColor(String message) {
        return ChatColor.stripColor(message);
    }

    public static HoverEvent hover(String s) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(s)});
    }
}
