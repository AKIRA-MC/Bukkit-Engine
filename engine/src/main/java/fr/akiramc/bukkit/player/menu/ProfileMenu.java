package fr.akiramc.bukkit.player.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.friend.FriendsMenu;
import fr.akiramc.bukkit.player.menu.history.HistoryMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.player.menu.ranks.RanksMenu;
import fr.akiramc.bukkit.player.menu.settings.SettingsMenu;
import fr.akiramc.bukkit.player.menu.statistics.StatisticsMenu;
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
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileMenu extends GlassMenu {
    private final Profile targetProfile;
    private final Guild guild;

    public ProfileMenu(Profile targetProfile, Guild guild) {
        this.setUpdateAfterClick(false);
        this.targetProfile = targetProfile;
        this.guild = guild;
    }

    @Override
    public String getTitle(Player player) {
        return "Mon Profil";
    }

    @Override
    public int getGlassColor() {
        return 15;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (targetProfile == null) {
            return new HashMap<>();
        }

        buttons.put(4, new ProfileButton(targetProfile));

        buttons.put(20, new RanksButton(targetProfile));
        buttons.put(21, new SettingsButton(targetProfile));

        buttons.put(23, new PunishmentsButton(targetProfile));
        buttons.put(24, new FriendsButton(targetProfile));

        buttons.put(30, new StatisticsButton(targetProfile));
        buttons.put(31, new PrestigeButton(targetProfile));
        buttons.put(32, new HistoryButton(targetProfile));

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

                BukkitAPI.getMenuHandler().openMenu(player1, new ProfileMenu(profile, guild));
            });
        }));

        return buttons;
    }

    @Override
    public int getSize() {
        return 5 * 9;
    }

    @RequiredArgsConstructor
    public class ProfileButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            Rank rank = profile.getRanks().getActiveGrant().getRank();
            ProfileCoins coins = profile.getCoins();
            String coinsFormatted = NumberUtils.coolFormat(coins.getCoins());

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(profile.getName()).setLore(
                    " ",
                    " §8» §7Grade: " + rank.getName(),
                    " §8» §7Hosts: " + ChatColor.DARK_AQUA + (profile.getRanks().hasUnlimitedHosts() ? "∞" : String.valueOf(profile.getHosts())) + " ✍",
                    " §8» §7Coins: " + ChatColor.YELLOW + coinsFormatted + " ⛁",
                    " §8» §7Guilde: " + (guild == null ? "§cAucune" : "§b" + guild.getName()),
                    " ",
                    " §8» §7Première connexion: " + ChatColor.GREEN + TimeUtil.formatDate(profile.getFirstSeen()),
                    " §8» §7Dernière connexion: " + ChatColor.GREEN + TimeUtil.formatDate(profile.getLastSeen()),
                    " §8» §7Temps de jeu: " + ChatColor.GREEN + TimeUtil.getReallyNiceTime2(profile.getPlayTime()),
                    " "
            ).setName("§6§l" + profile.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(profile, guild));
        }
    }

    @RequiredArgsConstructor
    public class FriendsButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet d'accéder à la liste");
            if (viewing) {
                lore.add("§7des amis de §b" + profile.getName() + "§7.");
            } else {
                lore.add("§7de vos amis.");
            }
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour y accéder");
            return new ItemBuilder(Material.NAME_TAG).setName("§6§lFriends").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(ProfileMenu.this, profile));
        }
    }

    @RequiredArgsConstructor
    private class SettingsButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet d'accéder à tous " + (viewing ? "les" : "vos"));
            if (viewing) {
                lore.add("§7paramètres de §b" + profile.getName() + "§7.");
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
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                player.sendMessage(CC.error("Vous ne pouvez pas modifier les paramètres de ce joueur."));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new SettingsMenu(ProfileMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class RanksButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            return new ItemBuilder(Material.WATCH).setName("§6§lGrades").setLore(
                    "§7Permet d'accéder à tous " + (viewing ? "les" : "vos"),
                    "§7grades" + (viewing ? " de §b" + profile.getName() + "§7." : "."),
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new RanksMenu(profile, ProfileMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class StatisticsButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lStatistiques").setLore(
                    "§7Permet d'accéder à toutes " + (viewing ? "les" : "vos"),
                    "§7statistiques" + (viewing ? " de §b" + profile.getName() + "§7." : "."),
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new StatisticsMenu(profile.getUniqueId(), profile.getName(), ProfileMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class PrestigeButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à l'avancement");
                lore.add("§7du niveau de prestige de");
                lore.add("§b" + profile.getName() + "§7.");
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
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à la liste de");
                lore.add("§7sanctions de §b" + profile.getName() + "§7.");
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
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentListMenu(ProfileMenu.this, profile.getName(), profile.getUniqueId(), true));
        }
    }

    @RequiredArgsConstructor
    private class HistoryButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Permet d'accéder à l'historique de");
                lore.add("§7parties de §b" + profile.getName() + "§7.");
            } else {
                lore.add("§7Permet d'accéder à votre");
                lore.add("§7historique de parties.");
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.BOOK).setName("§6§lHistorique de Parties").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new HistoryMenu(profile, ProfileMenu.this));
        }
    }
}
