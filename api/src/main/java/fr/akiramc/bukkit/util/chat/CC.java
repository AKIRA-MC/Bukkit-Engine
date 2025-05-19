package fr.akiramc.bukkit.util.chat;

import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;

import java.util.List;

public class CC {
    public static final String UNICODE_VERTICAL_BAR = "▎";
    public static final String UNICODE_CAUTION = "⚠";
    public static final String UNICODE_ARROW_LEFT = "◀";
    public static final String UNICODE_ARROW_RIGHT = "▶";
    public static final String UNICODE_ARROWS_LEFT = "«";
    public static final String UNICODE_ARROWS_RIGHT = "»";
    public static final String UNICODE_HEART = "❤";
    public static final String UNICODE_CIRCLE = "●";

    public static String AKIRA_PREFIX = "§6§lAKIRA";
    public static String FRIEND_PREFIX = "§d§lAMIS";
    public static String STAFF_PREFIX = "§c§lSTAFF";
    public static String UHC_PREFIX = "§e§lUHC";
    public static String AC_PREFIX = "§3§lAC";

    public static String GAME_PREFIX = "§e§l?";

    public static final String CLICK_ME = "§6§l» §eClique pour y accéder";

    public static String error(String s) {
        return "§4§l▎§c " + s;
    }

    public static String usage(String base, String params) {
        return "§7▎ §7[§6!§7] §fMerci d'utiliser §6/§e" + base + " §7" + params;
    }

    public static String prefix(String str, String basePrefix) {
        return (basePrefix.isEmpty() ? "" : (basePrefix + " ")) + "§7▎ §f" + str;
    }

    public static HoverEvent hover(String s) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(s)});
    }

    public static String translate(Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getTranslation(profile, key, placeholders);
    }

    public static List<String> translateList(Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getTranslations(profile, key, placeholders);
    }

    public static String translate(String prefix, Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return prefix(API.getTranslationHandler().getTranslation(profile, key, placeholders), prefix);
    }

    public static String translateOrDefault(Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getOrCreateTranslation(profile, key, defaultValue, placeholders);
    }

    public static List<String> translateListOrDefault(Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getOrCreateTranslations(profile, key, defaultValue, placeholders);
    }

    public static String translateOrDefault(String prefix, Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return prefix(API.getTranslationHandler().getOrCreateTranslation(profile, key, defaultValue, placeholders), prefix);
    }
}
