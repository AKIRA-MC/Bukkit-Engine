package fr.akiramc.bukkit.player.menu.settings;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.event.PlayerLanguageEvent;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LanguageMenu extends SmallPaginatedMenu {
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.#");

    private final BukkitEngine bukkitEngine;

    private final Menu oldMenu;

    public LanguageMenu(BukkitEngine bukkitEngine, Menu oldMenu) {
        this.bukkitEngine = bukkitEngine;
        this.oldMenu = oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (!profile.isChoseLang()) {
            return "Choose your language";
        }

        return CC.translate(player, "lang_menu_title");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (TranslationLang lang : TranslationLang.values()) {
            buttons.put(buttons.size(), new LangButton(lang));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public void onClose(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (!profile.isChoseLang()) {
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> BukkitAPI.getMenuHandler().openMenu(player, new LanguageMenu(bukkitEngine, oldMenu)), 1);
        }
    }

    @RequiredArgsConstructor
    public static class LangButton extends Button {
        private final TranslationLang lang;

        @Override
        public ItemStack getItem(Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            return new ItemBuilder(getHead().createItemStack(player)).setName(getName(profile)).setLore(getLore(profile)).toItemStack();
        }

        private String getName(Profile profile) {
            boolean using = profile.isChoseLang() && profile.getLang() == lang;
            return (using ? "§a§l" : "§6§l") + switch (lang) {
                case FR -> "Français";
                case EN -> "English";
                case DE -> "Deutsch";
            };
        }

        private Heads getHead() {
            return switch (lang) {
                case FR -> Heads.FRANCE;
                case EN -> Heads.USA;
                case DE -> Heads.GERMANY;
            };
        }

        private List<String> getLore(Profile profile) {
            double translated = lang.translated();
            String format = DECIMAL_FORMAT.format(translated * 100);
            ChatColor chatColor = translated >= 0.9 ? ChatColor.GREEN : translated >= 0.5 ? ChatColor.YELLOW : ChatColor.RED;
            boolean using = profile.isChoseLang() && profile.getLang() == lang;
            return switch (lang) {
                case FR -> List.of(
                        "§7Permet de passer sa langue",
                        "§7d'affichage en §bfrançais",
                        " ",
                        " §8» §7Traductions: " + chatColor + format + "%",
                        " ",
                        using ? "§4§l» §cLangue déjà utilisée" : "§6§l» §eClique pour changer"
                );
                case EN -> List.of(
                        "§7Allows you to switch your",
                        "§7display language to §benglish",
                        " ",
                        " §8» §7Translations: " + chatColor + format + "%",
                        " ",
                        using ? "§4§l» §cLanguage already used" : "§6§l» §eClick to change"
                );
                case DE -> List.of(
                        "§7Ermöglicht es, die Anzeigesprache",
                        "§7auf §bdeutsch §7zu ändern",
                        " ",
                        " §8» §7Übersetzungen: " + chatColor + format + "%",
                        " ",
                        using ? "§4§l» §cSprache bereits verwendet" : "§6§l» §eKlicken zum Ändern"
                );
            };
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.isChoseLang() && lang == profile.getLang()) {
                return;
            }

            profile.setChoseLang(true);
            profile.setLang(lang);
            API.getProfileHandler().saveProfile(profile);

            PlayerLanguageEvent event = new PlayerLanguageEvent(player, profile, lang);
            Bukkit.getPluginManager().callEvent(event);

            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "lang_selected_success", getName(profile)));
            player.closeInventory();
        }
    }
}
