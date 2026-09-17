package fr.akiramc.bukkit.player.menu.shop;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import fr.akiramc.shared.rank.shop.ShopItem;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static fr.akiramc.bukkit.server.lootbox.menu.LootBoxMenu.LootBoxButton.RARITY_TEXTURE;

@AllArgsConstructor
public class ShopMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;
    private ShopMenuType selectedType;
    private final Menu oldMenu;

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[] {2, 6, 10, 16, 28, 34, 38, 42}) {
            buttons.put(i, new GlassButton(15));
        }

        int i = 3;
        for (ShopMenuType type : ShopMenuType.values()) {
            buttons.put(i++, new SelectorButton(type));
        }

        if (selectedType == ShopMenuType.PRACTICE) {
            buttons.put(21, new LiteRankButton());
            buttons.put(23, new PrimeRankButton());
            buttons.put(31, new StatsResetButton());
        }

        if (selectedType == ShopMenuType.COINS) {
            buttons.put(21, new CoinsButton("2 500", "2.50", 1, ShopItem.COINS_1.getPackageId()));
            buttons.put(22, new CoinsButton("5 000", "4.90", 2, ShopItem.COINS_2.getPackageId()));
            buttons.put(23, new CoinsButton("10 000", "9.50", 3, ShopItem.COINS_3.getPackageId()));
            buttons.put(30, new CoinsButton("25 000", "22.50", 4, ShopItem.COINS_4.getPackageId()));
            buttons.put(31, new CoinsButton("50 000", "42.50", 5, ShopItem.COINS_5.getPackageId()));
            buttons.put(32, new CoinsButton("100 000", "80.00", 6, ShopItem.COINS_6.getPackageId()));
        }

        if (selectedType == ShopMenuType.UHC) {
            buttons.put(21, new HeianRankButton());
            buttons.put(22, new MeijiRankButton());
            buttons.put(23, new EdoRankButton());
            buttons.put(30, new ClassicLootBoxesButton());
            buttons.put(31, new EpicLootBoxesButton());
            buttons.put(32, new LegendaryLootBoxesButton());
        }

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 9 * 5;
    }

    @Override
    public int getGlassColor() {
        return selectedType == ShopMenuType.PRACTICE ? 14 : selectedType == ShopMenuType.UHC ? 5 : 4;
    }

    @Override
    public String getTitle(Player player) {
        return "Shop Menu";
    }

    @RequiredArgsConstructor
    private class SelectorButton extends Button {
        private final ShopMenuType type;

        @Override
        public ItemStack getItem(Player player) {
            boolean selected = selectedType == type;
            ItemBuilder itemBuilder = new ItemBuilder(type.getMaterial()).setName(type.getName() + (selected ? " §a§l✔" : ""))
                    .setLore(CC.translateList(player, "shop_menu_type_lore")).addLoreLine(" ");
            if (selected) {
                if (type.getMaterial() == Material.GOLDEN_APPLE) {
                    itemBuilder.setDurability(1);
                } else {
                    itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
                }
            }

            itemBuilder.addLoreLine(CC.translate(player, selected ? "already_selected" : "click_me"));
            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 2f);
            if (type == selectedType) {
                return;
            }

            selectedType = type;
        }
    }

    private class LiteRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(11).setName("§e§lLite ✰ §8(§730 days§8)").setLore(
                    " ",
                    " §6▪ §eDouble-Jump",
                    " §6▪ §e100ms Ping Range",
                    " §6▪ §eParty of 12 Players",
                    " §6▪ §e7 Name Colors",
                    " ",
                    " §6▪ §fCoins: §e5 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 5000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 5000);
                API.getRankHandler().handlePurchase(profile, ShopItem.PRACTICE_LITE);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class PrimeRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(14).setName("§6§lPrime ✪ §8(§730 days§8)").setLore(
                    " ",
                    " §6▪ §eFly in the Lobby",
                    " §6▪ §eFull Ping Range",
                    " §6▪ §eParty of Unlimited Players",
                    " §6▪ §eAll Name Colors",
                    " §6▪ §eAccess to /disguise",
                    " §6▪ §eAccess to /party broadcast",
                    " ",
                    " §6▪ §fCoins: §e10 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 10000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 10000);
                API.getRankHandler().handlePurchase(profile, ShopItem.PRACTICE_PRIME);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class StatsResetButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BOOK).setName("§c§lStats Reset").setLore(
                    "§7Gives a stats reset token",
                    "§7for the practice stats.",
                    " ",
                    " §6▪ §fCoins: §e15 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 15000) {
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 15000);
                profile.setPracticeStatsReset(profile.getPracticeStatsReset() + 1);
                player.sendMessage(CC.translate(player, "shop_purchase"));
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class HeianRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(10).setName("§a§lHeian §8(§730 days§8)").setLore(
                    " ",
                    " §2▪ §a3 tickets d'host",
                    " §2▪ §aDouble Jump dans le lobby",
                    " §2▪ §aAnnonce de connexion",
                    " §2▪ §a1 LootBox aléatoire",
                    " §2▪ §a3 blacklists par game",
                    " §2▪ §a3 pré-configurations",
                    " §2▪ §a1.25x Booster d'XP",
                    " §2▪ §a1.25x Booster de Coins",
                    " §2▪ §aFriendlist de 30 places",
                    " ",
                    " §6▪ §fCoins: §e5 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 5000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 5000);
                API.getRankHandler().handlePurchase(profile, ShopItem.UHC_HEIAN);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class MeijiRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(6).setName("§9§lMeiji §8(§730 days§8)").setLore(
                    " ",
                    " §9▪ §b15 tickets d'host",
                    " §9▪ §bFly dans le lobby",
                    " §9▪ §bAnnonce de connexion",
                    " §9▪ §b5 LootBox aléatoire",
                    " §9▪ §b10 blacklists par game",
                    " §9▪ §b10 pré-configurations",
                    " §9▪ §b1.5x Booster d'XP",
                    " §9▪ §b1.5x Booster de Coins",
                    " §9▪ §bFriendlist de 60 places",
                    " ",
                    " §6▪ §fGrade §e§lLite §e✰§f en §6Practice",
                    " ",
                    " §6▪ §fCoins: §e17 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 17000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 17000);
                API.getRankHandler().handlePurchase(profile, ShopItem.UHC_MEIJI);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class EdoRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(5).setName("§5§lEdo §8(§730 days§8)").setLore(
                    " ",
                    " §5▪ §dHosts illimités ✔",
                    " §5▪ §dFly dans le lobby",
                    " §5▪ §dAnnonce de connexion",
                    " §5▪ §d10 LootBox aléatoire",
                    " §5▪ §d∞ blacklists par game",
                    " §5▪ §d∞ pré-configurations",
                    " §5▪ §d1.75x Booster d'XP",
                    " §5▪ §d1.75x Booster de Coins",
                    " §5▪ §dFriendlist illimitée ✔",
                    " ",
                    " §6▪ §fGrade §6§lPrime §e✪§f en §6Practice",
                    " ",
                    " §6▪ §fCoins: §e35 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 35000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 35000);
                API.getRankHandler().handlePurchase(profile, ShopItem.UHC_EDO);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class ClassicLootBoxesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setName("§e§lLootbox Classique").setLore(
                    "§7Permet d'obtenir un rôle",
                    "§7commun avec d'autres petites",
                    "§7récompenses.",
                    " ",
                    " §6▪ §fCoins: §e1 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).setTextureUrl(RARITY_TEXTURE.get(LootBoxRarity.COMMON)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 1000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 1000);
                API.getRankHandler().handlePurchase(profile, ShopItem.CLASSIC_1);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class EpicLootBoxesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setName("§5§lLootbox Épique").setLore(
                    "§7Permet d'obtenir un rôle",
                    "§7rare avec d'autres bonnes",
                    "§7récompenses.",
                    " ",
                    " §6▪ §fCoins: §e2 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).setTextureUrl(RARITY_TEXTURE.get(LootBoxRarity.RARE)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 2000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 2000);
                API.getRankHandler().handlePurchase(profile, ShopItem.EPIC_1);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    private class LegendaryLootBoxesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setName("§6§lLootbox Légendaire").setLore(
                    "§7Permet d'obtenir un rôle",
                    "§7légendaire avec d'autres très",
                    "§7bonnes récompenses.",
                    " ",
                    " §6▪ §fCoins: §e3 000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).setTextureUrl(RARITY_TEXTURE.get(LootBoxRarity.LEGENDARY)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 3000) {
                BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, ShopMenuType.COINS, oldMenu));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 3000);
                API.getRankHandler().handlePurchase(profile, ShopItem.LEGENDARY_1);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                
            }));
        }
    }

    @RequiredArgsConstructor
    private class CoinsButton extends Button {
        private final String coins;
        private final String euros;
        private final int amount;
        private final long tebexId;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.GOLD_INGOT).setAmount(amount).setName("§e§l" + coins + " Coins ⛁").setLore(
                    " ",
                    " §6▪ §f" + CC.translate(player, "price") + ": §6" + euros + " euros",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (bukkitEngine.getTebexHandler() == null) {
                player.sendMessage("§cThe shop is currently unavailable.");
                return;
            }
            bukkitEngine.getTebexHandler().createPlayerBasket(player)
                    .thenCompose(basketIdent -> {
                        if (basketIdent == null) {
                            return CompletableFuture.completedFuture(null);
                        }
                        return bukkitEngine.getTebexHandler().getAPI().getBasketManager()
                                .addPackage(basketIdent, tebexId)
                                .thenApply(_ -> basketIdent);
                    }).thenCompose(basketIdent -> {
                        if (basketIdent == null) {
                            return CompletableFuture.completedFuture(false);
                        }
                        return bukkitEngine.getTebexHandler().openCheckout(player, basketIdent);
                    }).exceptionally(_ -> false);
        }
    }
}
