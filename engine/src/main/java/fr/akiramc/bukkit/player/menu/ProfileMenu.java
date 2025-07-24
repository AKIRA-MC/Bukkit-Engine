package fr.akiramc.bukkit.player.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.friend.FriendsMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.player.menu.ranks.RanksMenu;
import fr.akiramc.bukkit.player.menu.settings.LanguageMenu;
import fr.akiramc.bukkit.util.BukkitTimeUtil;
import fr.akiramc.bukkit.util.ProgressBar;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.profile.modules.level.ProfileLevel;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.util.NumberUtils;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class ProfileMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;

    private final Profile targetProfile;
    private final Guild guild;

    private final Menu oldMenu;

    public ProfileMenu(BukkitEngine bukkitEngine, Profile targetProfile, Guild guild, Menu oldMenu) {
        this.setUpdateAfterClick(false);
        this.bukkitEngine = bukkitEngine;
        this.targetProfile = targetProfile;
        this.guild = guild;
        this.oldMenu = oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 11;
    }

    @Override
    public String getTitle(Player player) {
        return CC.translate(player, "profile_title");
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (targetProfile == null) {
            return new HashMap<>();
        }

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 27, 35, 36, 37, 43, 44}) {
            buttons.put(i, new GlassButton(this.getGlassColor()));
        }

        for (int i : new int[]{2, 3, 5, 6, 10, 16, 26, 28, 34, 38, 39, 41, 42}) {
            buttons.put(i, new GlassButton(15));
        }

        buttons.put(4, new ProfileButton(bukkitEngine, targetProfile, this, guild));

        buttons.put(20, new RanksButton());
        buttons.put(21, new SettingsButton());
        buttons.put(22, new LanguageButton());
        buttons.put(23, new PunishmentsButton());
        buttons.put(24, new AchievementsButton());

        buttons.put(30, new StatisticsButton());
        buttons.put(31, new LevelButton());
        buttons.put(32, new MatchButton());

        buttons.put(26, new AnvilButton(new ItemBuilder(Material.PAPER).setName(CC.translate(player, "profile_search"))
                .setLore(CC.translateList(player, "profile_search_lore")).toItemStack(), CC.translate(player, "profile_search_title"), "Name",
                (player1, s) -> API.getProfileHandler().loadProfile(s, profile -> {
                    if (profile == null) {
                        player1.sendMessage(CC.prefix("§cLe joueur §4" + s + "§c n'existe pas", CC.AKIRA_PREFIX));
                        BukkitAPI.getMenuHandler().openMenu(player1, this);
                        return;
                    }

                    BukkitAPI.getMenuHandler().openMenu(player1, new ProfileMenu(bukkitEngine, profile, guild, oldMenu));
                })));

        if (oldMenu != null) {
            buttons.put(0, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 5 * 9;
    }

    @RequiredArgsConstructor
    public static class ProfileButton extends Button {
        private final BukkitEngine bukkitEngine;
        private final Profile targetProfile;
        private final Menu menu;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            Rank rank = targetProfile.getRanks().getActiveGrant().getRank();
            ProfileCoins coins = targetProfile.getCoins();
            String coinsFormatted = NumberUtils.coolFormat(coins.getCoins());

            List<String> lore = CC.translateList(player, "profile_description",
                    rank.getName(),
                    targetProfile.getRanks().hasUnlimitedHosts() ? "∞" : String.valueOf(targetProfile.getHosts()),
                    coinsFormatted,
                    guild == null ? "§c" + CC.translate(player, "none") : "§b" + guild.getName(),
                    TimeUtil.formatDate(targetProfile.getFirstSeen()),
                    TimeUtil.formatDate(targetProfile.getLastSeen()),
                    BukkitTimeUtil.compactedDuration(targetProfile.getPlayTime())
            );
            lore.add(" ");

            if (!(menu instanceof ProfileMenu)) {
                lore.add(CC.translate(player, "click_me"));
            }
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(lore)
                    .setSkullOwner(targetProfile.getName()).setName("§6§l" + targetProfile.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (menu instanceof ProfileMenu) {
                return;
            }
            BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(bukkitEngine, targetProfile, guild, menu));
        }
    }

    @RequiredArgsConstructor
    private class SettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_settings_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_settings_lore_self"));
            }
            lore.add(" ");
            if (viewing) {
                lore.add(CC.translate(player, "click_me_disabled"));
            } else {
                lore.add(CC.translate(player, "click_me"));
            }

            return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName(CC.translate(player, "profile_settings_title")).setLore(lore).toItemStack();
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                return;
            }

            Menu settingsMenu = bukkitEngine.getMenuOverrider().getSettingsMenu().getConstructor(Menu.class).newInstance(ProfileMenu.this);
            BukkitAPI.getMenuHandler().openMenu(player, settingsMenu);
        }
    }

    @RequiredArgsConstructor
    private class RanksButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_ranks_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_ranks_lore_self"));
            }

            if (!targetProfile.getRanks().getActiveGrants().isEmpty()) {
                lore.add(" ");

                List<ProfileGrant> orderedGrants = targetProfile.getRanks().getActiveGrants().stream()
                        .sorted((o1, o2) -> Integer.compare(o2.getRank().getWeight(), o1.getRank().getWeight()))
                        .toList();
                for (ProfileGrant activeGrant : orderedGrants) {
                    Rank rank = activeGrant.getRank();
                    String time = formatTime(activeGrant.getExpiration() - System.currentTimeMillis());
                    boolean duration = activeGrant.getExpiration() > 0;
                    lore.add(" §8▪ " + rank.getName() + (duration ? " §7(§c" + time + "§7)" : ""));
                }
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.NAME_TAG).setName(CC.translate(player, "profile_ranks_title")).setLore(lore).toItemStack();
        }

        private String formatTime(long time) {
            long seconds = time / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;
            long weeks = days / 7;
            long months = weeks / 4;
            long years = months / 12;

            if (years > 0) {
                return years + "y";
            } else if (months > 0) {
                return months + "mo";
            } else if (weeks > 0) {
                return weeks + "w";
            } else if (days > 0) {
                return days + "d";
            } else if (hours > 0) {
                return hours + "h";
            } else if (minutes > 0) {
                return minutes + "m";
            } else {
                return seconds + "s";
            }
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new RanksMenu(targetProfile, ProfileMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class StatisticsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_stats_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_stats_lore_self"));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.ITEM_FRAME).setName(CC.translate(player, "profile_stats_title")).setLore(lore).toItemStack();
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, ClickType clickType) {
            Menu statisticsMenu = bukkitEngine.getMenuOverrider().getStatisticsMenu().getConstructor(Menu.class, UUID.class, String.class)
                    .newInstance(ProfileMenu.this, targetProfile.getUniqueId(), targetProfile.getName());
            BukkitAPI.getMenuHandler().openMenu(player, statisticsMenu);
        }
    }

    @RequiredArgsConstructor
    private class LevelButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileLevel profileLevel = targetProfile.getLevel();

            String progressBar = ProgressBar.getProgressBar(
                    profileLevel.getExperience(),
                    profileLevel.getExperienceNeeded(),
                    20
            );
            List<String> lore = new ArrayList<>(CC.translateList(player, "profile_level_lore_self",
                    formatLevel(player, profileLevel.getPrestigeLevel()),
                    profileLevel.getPrestigeLevel() <= 0 ? "§c" + CC.translate(player, "none") : profileLevel.getPrestigeColor() + profileLevel.getPrestigeType().getSymbol(),
                    "§f" + profileLevel.getLevel() + " §8[" + progressBar + "§8] §f" + (profileLevel.getLevel() + 1),
                    String.valueOf(profileLevel.getExperience()),
                    String.valueOf(profileLevel.getExperienceNeeded())
            ));
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.BREWING_STAND_ITEM).setName(CC.translate(player, "profile_level_title")).setLore(lore).toItemStack();
        }

        private String formatLevel(Player player, int prestigeLevel) {
            return switch (prestigeLevel) {
                case 0 -> "§c" + CC.translate(player, "none");
                case 1 -> "§ePrestige I";
                case 2 -> "§ePrestige II";
                case 3 -> "§ePrestige III";
                case 4 -> "§ePrestige IV";
                case 5 -> "§ePrestige V";
                case 6 -> "§ePrestige VI";
                case 7 -> "§ePrestige VII";
                case 8 -> "§ePrestige VIII";
                case 9 -> "§ePrestige IX";
                case 10 -> "§ePrestige X §8(§cMax§8)";
                default -> "§cInconnu";
            };
        }
    }

    @RequiredArgsConstructor
    private class PunishmentsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_punishments_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_punishments_lore_self"));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.COMPASS).setName(CC.translate(player, "profile_punishments_title")).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentListMenu(ProfileMenu.this, targetProfile.getName(),
                    targetProfile.getUniqueId(), true));
        }
    }

    @RequiredArgsConstructor
    private class MatchButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_matchhistory_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_matchhistory_lore_self"));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName(CC.translate(player, "profile_matchhistory_title")).setLore(lore).toItemStack();
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, ClickType clickType) {
            Menu MatchMenu = bukkitEngine.getMenuOverrider().getMatchMatchMenu().getConstructor(Menu.class, Profile.class)
                    .newInstance(ProfileMenu.this, targetProfile);
            BukkitAPI.getMenuHandler().openMenu(player, MatchMenu);
        }
    }

    private class LanguageButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder itemBuilder =  new ItemBuilder(Heads.EARTH.createItemStack(player)).setName(CC.translate(player, "profile_language_title"));
            List<String> lore = new ArrayList<>();
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            String langDisplay = targetProfile.getLang() == TranslationLang.EN ? "English" : targetProfile.getLang() == TranslationLang.FR ? "Français" : "Deutsch";
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_language_lore_other", langDisplay, targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_language_lore_self", langDisplay));
            }

            lore.add(" ");
            if (viewing) {
                lore.add(CC.translate(player, "click_me_disabled"));
            } else {
                lore.add(CC.translate(player, "click_me"));
            }

            itemBuilder.setLore(lore);
            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new LanguageMenu(bukkitEngine, ProfileMenu.this));
        }
    }

    private class AchievementsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "profile_achievements_lore_other", targetProfile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "profile_achievements_lore_self"));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "click_me"));

            return new ItemBuilder(Material.DIAMOND).setName(CC.translate(player, "profile_achievements_title")).setLore(lore).toItemStack();
        }
    }
}
