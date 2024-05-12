package fr.akiramc.bukkit.player.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.friend.FriendsMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.player.menu.ranks.RanksMenu;
import fr.akiramc.bukkit.player.menu.settings.LanguageMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.util.NumberUtils;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.ChatColor;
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
    private final MenuI18n locale;

    public ProfileMenu(BukkitEngine bukkitEngine, Profile targetProfile, Guild guild, Menu oldMenu) {
        this.setUpdateAfterClick(false);
        this.bukkitEngine = bukkitEngine;
        this.targetProfile = targetProfile;
        this.guild = guild;
        this.oldMenu = oldMenu;
        this.locale = API.translation(MenuI18n.class, targetProfile);
    }

    @Override
    public String getTitle(Player player) {
        return "Mon Profil";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (targetProfile == null) {
            return new HashMap<>();
        }

        buttons.put(4, new ProfileButton(bukkitEngine, targetProfile, this, guild, locale));

        buttons.put(20, new RanksButton());
        buttons.put(21, new SettingsButton());
        buttons.put(22, new LanguageButton(bukkitEngine, targetProfile, guild, oldMenu, locale));
        buttons.put(23, new PunishmentsButton());
        buttons.put(24, new FriendsButton());

        buttons.put(30, new StatisticsButton());
        buttons.put(31, new PrestigeButton());
        buttons.put(32, new HistoryButton());

        buttons.put(26, new AnvilButton(new ItemBuilder(Material.SIGN).setName("§6§lRechercher un joueur").setLore(
                "§7Permet de rechercher le profil",
                "§7de n'importe quel §ejoueur§7.",
                " ",
                CC.CLICK_ME
        ).toItemStack(), "Rechercher un joueur", "Joueur", (player1, s) -> {
            API.getProfileHandler().loadProfile(s, profile -> {
                if (profile == null) {
                    player1.sendMessage(CC.error("Ce joueur n'existe pas."));
                    BukkitAPI.getMenuHandler().openMenu(player1, this);
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player1, new ProfileMenu(bukkitEngine, profile, guild, oldMenu));
            });
        }));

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
        private final MenuI18n locale;

        @Override
        public ItemStack getItem(Player player) {
            Rank rank = targetProfile.getRanks().getActiveGrant().getRank();
            ProfileCoins coins = targetProfile.getCoins();
            String coinsFormatted = NumberUtils.coolFormat(coins.getCoins());

            List<String> lore = locale.getProfileMenuProfileButtonLore();

            lore.replaceAll(s -> s.replace("{rank}", rank.getName())
                                  .replace("{hosts}", targetProfile.getRanks().hasUnlimitedHosts() ? "∞" :
                                          String.valueOf(targetProfile.getHosts()))
                                  .replace("{as_hosts}", String.valueOf(targetProfile.getAsHosts()))
                                  .replace("{coins}", coinsFormatted)
                                  .replace("{guild}", guild == null ? locale.getProfileMenuProfileButtonNoGuild() :
                                          "§b" + guild.getName())
                                  .replace("{first_join}", TimeUtil.formatDate(targetProfile.getFirstSeen()))
                                  .replace("{last_join}", TimeUtil.formatDate(targetProfile.getLastSeen()))
                                  .replace("{playtime}", TimeUtil.getReallyNiceTime2(targetProfile.getPlayTime()))
            );

            if (!(menu instanceof ProfileMenu)) {
                lore.add(locale.getProfileMenuProfileButtonClickMe());
            }
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(lore)
                    .setSkullOwner(targetProfile.getName()).setName("§6§l" + targetProfile.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(bukkitEngine, targetProfile, guild, menu));
        }
    }

    @RequiredArgsConstructor
    public class FriendsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet d'accéder à la liste");
            if (viewing) {
                lore.add("§7des amis de §b" + targetProfile.getName() + "§7.");
            } else {
                lore.add("§7de vos amis.");
            }
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour y accéder");
            return new ItemBuilder(Material.NAME_TAG).setName("§6§lFriends").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(ProfileMenu.this, targetProfile));
        }
    }

    @RequiredArgsConstructor
    private class SettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet d'accéder à tous " + (viewing ? "les" : "vos"));
            if (viewing) {
                lore.add("§7paramètres de §b" + targetProfile.getName() + "§7.");
            } else {
                lore.add("§7vos paramètres.");
            }
            lore.add(" ");
            if (viewing) {
                lore.add("§4§l» §c§mCliquez-ici pour y accéder");
            } else {
                lore.add(CC.CLICK_ME);
            }

            return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName("§6§lParamètres").setLore(lore).toItemStack();
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                player.sendMessage(CC.error("Vous ne pouvez pas modifier les paramètres de ce joueur."));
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
            return new ItemBuilder(Material.WATCH).setName("§6§lGrades").setLore(
                    "§7Permet d'accéder à tous " + (viewing ? "les" : "vos"),
                    "§7grades" + (viewing ? " de §b" + targetProfile.getName() + "§7." : "."),
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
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
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lStatistiques").setLore(
                    "§7Permet d'accéder à toutes " + (viewing ? "les" : "vos"),
                    "§7statistiques" + (viewing ? " de §b" + targetProfile.getName() + "§7." : "."),
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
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
    private class PrestigeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à l'avancement");
                lore.add("§7du niveau de prestige de");
                lore.add("§b" + targetProfile.getName() + "§7.");
            } else {
                lore.add("§7Permet d'accéder à votre");
                lore.add("§7avancement du niveau de");
                lore.add("§7prestige.");
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.NETHER_STAR).setName("§6§lPrestige §8(§cBientôt§8)").setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PunishmentsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à la liste de");
                lore.add("§7sanctions de §b" + targetProfile.getName() + "§7.");
            } else {
                lore.add("§7Permet d'accéder à votre liste");
                lore.add("§7de sanctions.");
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.COMPASS).setName("§6§lSanctions").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentListMenu(ProfileMenu.this, targetProfile.getName(),
                    targetProfile.getUniqueId(), true));
        }
    }

    @RequiredArgsConstructor
    private class HistoryButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !targetProfile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à l'historique de");
                lore.add("§7parties de §b" + targetProfile.getName() + "§7.");
            } else {
                lore.add("§7Permet d'accéder à votre");
                lore.add("§7historique de parties.");
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.BOOK).setName("§6§lHistorique de Parties").setLore(lore).toItemStack();
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, ClickType clickType) {
            Menu historyMenu = bukkitEngine.getMenuOverrider().getMatchHistoryMenu().getConstructor(Menu.class, Profile.class)
                    .newInstance(ProfileMenu.this, targetProfile);
            BukkitAPI.getMenuHandler().openMenu(player, historyMenu);
        }
    }

    @RequiredArgsConstructor
    private static class LanguageButton extends Button {
        private final BukkitEngine bukkitEngine;

        private final Profile targetProfile;
        private final Guild guild;

        private final Menu oldMenu;
        private final MenuI18n locale;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NOTE_BLOCK)
                    .setName(locale.getProfileMenuLanguageButtonName())
                    .setLore(locale.getProfileMenuLanguageButtonLore())
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new LanguageMenu(bukkitEngine, targetProfile, guild, oldMenu));
        }
    }
}
