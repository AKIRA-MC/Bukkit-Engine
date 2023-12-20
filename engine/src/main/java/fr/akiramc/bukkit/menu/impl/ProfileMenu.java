package fr.akiramc.bukkit.menu.impl;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.menu.impl.blacklist.BlacklistMenu;
import fr.akiramc.bukkit.menu.impl.friend.FriendsMenu;
import fr.akiramc.bukkit.menu.impl.guild.GuildInfoMenu;
import fr.akiramc.bukkit.menu.impl.history.HistoryMenu;
import fr.akiramc.bukkit.menu.impl.ignore.IgnoreListMenu;
import fr.akiramc.bukkit.menu.impl.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.menu.impl.ranks.RanksMenu;
import fr.akiramc.bukkit.menu.impl.settings.SettingsMenu;
import fr.akiramc.bukkit.menu.impl.statistics.StatisticsMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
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
        return 3;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (targetProfile == null) {
            return new HashMap<>();
        }

        boolean viewing = !player.getUniqueId().equals(targetProfile.getUniqueId());

        buttons.put(2, new ProfileButton(targetProfile, true, guild));
        buttons.put(3, new FriendsButton(targetProfile, false, guild));
        buttons.put(4, new GuildButton(targetProfile, false, guild));
        buttons.put(5, new BlockedPlayersButton(targetProfile, false, guild));
        buttons.put(6, new BlacklistButton(targetProfile, false, guild));

        buttons.put(21, new RanksButton(targetProfile));
        buttons.put(22, new StatisticsButton(targetProfile));
        buttons.put(23, new PrestigeButton(targetProfile));
        buttons.put(30, new PunishmentsButton(targetProfile));
        buttons.put(31, new HistoryButton(targetProfile));
        if (viewing) {
            buttons.put(32, new AnvilButton(new ItemBuilder(Material.SIGN).setName("§e§lRechercher un joueur").setLore(
                    "§fPermet de rechercher le profil",
                    "§fde n'importe quel §ejoueur§f.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack(), "Rechercher un joueur", "Joueur", (player1, s) -> {
                API.getProfileHandler().loadProfile(s, profile -> {
                    if (profile == null) {
                        player1.sendMessage(CC.error("Ce joueur n'existe pas."));
                        player1.closeInventory();
                        return;
                    }

                    BukkitAPI.getMenuHandler().openMenu(player1, new ProfileMenu(profile, guild));
                });
            }));
        } else {
            buttons.put(32, new SettingsButton(targetProfile));
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 5 * 9;
    }

    @RequiredArgsConstructor
    public static class ProfileButton extends Button {
        private final Profile profile;
        private final boolean selected;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            Rank rank = profile.getRanks().getActiveGrant().getRank();
            String coinsFormatted = NumberUtils.coolFormat(profile.getCoins());

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(profile.getName())
                    .setName("§e§l" + profile.getName()).setLore(
                            " ",
                            " §8» §7Grade : " + rank.getName(),
                            " §8» §7Hosts : " + ChatColor.DARK_AQUA +
                                    (profile.getRanks().hasUnlimitedHosts() ? "∞" : String.valueOf(profile.getHosts())) + " ✍",
                            " §8» §7Coins : " + ChatColor.YELLOW + coinsFormatted + " ⛁",
                            " ",
                            " §8» §7Première connexion : " + ChatColor.GREEN + TimeUtil.formatDate(profile.getFirstSeen()),
                            " §8» §7Dernière connexion : " + ChatColor.GREEN + TimeUtil.formatDate(profile.getLastSeen()),
                            " §8» §7Temps de jeu : " + ChatColor.GREEN + TimeUtil.getReallyNiceTime2(profile.getPlayTime()),
                            " ",
                            selected ? "§4§l» §cVous êtes déjà sur cette page" : "§6§l» §eCliquez-ici pour y accéder"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(profile, guild));
        }
    }

    @RequiredArgsConstructor
    public static class GuildButton extends Button {
        private final Profile profile;
        private final boolean selected;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§fPermet d'accéder à la §eguilde§f que");
            if (viewing) {
                lore.add("§e" + profile.getName() + "§f a §arejoint§f.");
            } else {
                lore.add("§fque vous avez §arejoint§f.");
            }
            lore.add(" ");
            lore.add(" §8» §7Guilde : " + ChatColor.GREEN + (guild == null ? "Aucune" : guild.getName()));
            lore.add(" ");
            lore.add(selected ? "§4§l» §cVous êtes déjà sur cette page" : "§6§l» §eCliquez-ici pour y accéder");

            return new ItemBuilder((selected ? Heads.AQUA_G : Heads.GRAY_G).toItemStack()).setName("§3§lGuilde").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new GuildInfoMenu(profile, guild));
        }
    }

    @RequiredArgsConstructor
    public static class FriendsButton extends Button {
        private final Profile profile;
        private final boolean selected;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§fPermet d'accéder à la liste des joueurs");
            if (viewing) {
                lore.add("§fque §e" + profile.getName() + "§f a §aajouté§f en tant qu'ami.");
            } else {
                lore.add("§fque vous avez §aajouté§f en tant qu'ami.");
            }
            lore.add(" ");
            lore.add(" §8» §7Amis : " + ChatColor.GREEN + profile.getFriends().getFriends().size());
            lore.add(" ");
            lore.add(selected ? "§4§l» §cVous êtes déjà sur cette page" : "§6§l» §eCliquez-ici pour y accéder");
            return new ItemBuilder((selected ? Heads.RED_F : Heads.GRAY_F).toItemStack()).setName("§c§lAmis").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(profile, false, guild));
        }
    }

    @RequiredArgsConstructor
    public static class BlockedPlayersButton extends Button {
        private final Profile profile;
        private final boolean selected;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§fPermet d'accéder à la liste des joueurs");
            if (viewing) {
                lore.add("§fque §e" + profile.getName() + "§f a §cignoré§f.");
            } else {
                lore.add("§fque vous avez §cignoré§f.");
                lore.add(" ");
                lore.add(" §8» §7Ignorés : " + ChatColor.GREEN + profile.getBlocks().getIgnoredPlayers().size());
            }
            lore.add(" ");
            lore.add(selected ? "§4§l» §cVous êtes déjà sur cette page" :
                    (viewing ? "§4§l» §cVous ne pouvez pas accéder à cette page" : "§6§l» §eCliquez-ici pour y accéder"));

            return new ItemBuilder((selected ? Heads.YELLOW_I : Heads.GRAY_I).toItemStack())
                    .setName("§c§lJoueurs Ignorés").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new IgnoreListMenu(guild));
        }
    }

    @RequiredArgsConstructor
    public static class BlacklistButton extends Button {
        private final Profile profile;
        private final boolean selected;
        private final Guild guild;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add("§fPermet d'accéder à la liste des joueurs");
            if (viewing) {
                lore.add("§fque §e" + profile.getName() + "§f a §6blacklist§f.");
            } else {
                lore.add("§fque vous avez §6blacklist§f.");
                lore.add(" ");
                lore.add(" §8» §7Blacklist : " + ChatColor.GREEN + profile.getBlacklists().getBlacklistedPlayers().size());
            }
            lore.add(" ");
            lore.add(selected ? "§4§l» §cVous êtes déjà sur cette page" : (viewing ? "§4§l» §cVous ne pouvez pas accéder à cette page" :
                    "§6§l» §eCliquez-ici pour y accéder"));

            return new ItemBuilder((selected ? Heads.ORANGE_B : Heads.GRAY_B).toItemStack())
                    .setName("§6§lListe noire").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            if (viewing) {
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new BlacklistMenu(guild));
        }
    }

    @RequiredArgsConstructor
    private class SettingsButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName("§c§lParamètres").setLore(
                    "§fPermet d'accéder à tous les paramètres",
                    "§fde votre §cprofil§f.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SettingsMenu(ProfileMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class RanksButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            return new ItemBuilder(Material.WATCH).setName("§e§lGrades").setLore(
                    "§fPermet d'accéder à tous les §egrades§f",
                    "§fque " + (viewing ? "§e" + profile.getName() + "§f possède." : "§fque vous possédez."),
                    " ",
                    " §8» §7Grades : " + ChatColor.GREEN + profile.getRanks().getAllGrants().size(),
                    " §8» §7Grades actifs : " + ChatColor.GREEN + profile.getRanks().getActiveGrants().size(),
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
            return new ItemBuilder(Material.ITEM_FRAME).setName("§a§lStatistiques").setLore(
                    "§fPermet d'accéder à toutes les §estatistiques",
                    (viewing ? "§fde §a" + profile.getName() + "§f." : "§fdes différents modes de jeux."),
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
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lPrestige §8(§cBientôt§8)").setLore(
                    "§fPermet d'accéder à tous les §aprestiges",
                    "§fque " + (viewing ? "§e" + profile.getName() + "§f a obtenu." : "§fque vous avez obtenu."),
                    " ",
                    "§4§l» §cCliquez-ici pour y accéder"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PunishmentsButton extends Button {
        private final Profile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            return new ItemBuilder(Material.IRON_FENCE).setName("§c§lSanctions").setLore(
                    "§fPermet d'accéder à la liste de sanctions",
                    "§fque " + (viewing ? "§c" + profile.getName() + "§f a reçu." : "§fque vous avez reçu."),
                    " ",
                    "§6§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentListMenu(ProfileMenu.this, profile.getName(),
                    profile.getUniqueId(), true));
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
                lore.add("§fPermet d'accéder à l'historique de parties");
                lore.add("§fde §6" + profile.getName() + "§f sur les différents");
                lore.add("§fmodes de jeux.");
            } else {
                lore.add("§fPermet d'accéder à vos parties");
                lore.add("§fsur les différents modes de jeux.");
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour y accéder");

            return new ItemBuilder(Material.BOOK).setName("§6§lHistorique").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new HistoryMenu(profile, ProfileMenu.this));
        }
    }
}
