package fr.akiramc.bukkit.util.chat;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang.StringEscapeUtils;

public class CC {
    public static final String UNICODE_VERTICAL_BAR = StringEscapeUtils.unescapeJava("┃");
    public static final String UNICODE_CAUTION = StringEscapeUtils.unescapeJava("⚠");
    public static final String UNICODE_ARROW_LEFT = StringEscapeUtils.unescapeJava("◀");
    public static final String UNICODE_ARROW_RIGHT = StringEscapeUtils.unescapeJava("▶");
    public static final String UNICODE_ARROWS_LEFT = StringEscapeUtils.unescapeJava("«");
    public static final String UNICODE_ARROWS_RIGHT = StringEscapeUtils.unescapeJava("»");
    public static final String UNICODE_HEART = StringEscapeUtils.unescapeJava("❤");
    public static final String UNICODE_CIRCLE = "●";
    public static final String AKIRA_PREFIX = "§6§lAKIRA";
    public static final String FRIEND_PREFIX = "§d§lAMIS";
    public static final String STAFF_PREFIX = "§c§lSTAFF";

    public static final String PREFIX = StringEscapeUtils.unescapeJava("§8§l┃§f ");
    public static final String CLICK_ME = "§6§l» §eClique pour y accéder";

    public static String error(String s) {
        return "§4§l┃§c " + s;
    }

    public static String usage(String base, String params) {
        return "§7┃ §7[§6!§7] §fMerci d'utiliser §6/§e" + base + " §7" + params;
    }

    public static String prefix(String s) {
        return PREFIX + "§f" + s;
    }

    public static String prefix(String str, String basePrefix) {
        return basePrefix + " §7▎ §f" + str;
    }

    public static HoverEvent hover(String s) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(s)});
    }
}
