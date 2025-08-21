package fr.akiramc.bukkit.player.menu.shop;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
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

@AllArgsConstructor
public class ShopMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;
    private ShopMenuType selectedType;
    private final Menu oldMenu;

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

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
            buttons.put(21, new CoinsButton("2 500", "2.50", 1, 6996355));
            buttons.put(22, new CoinsButton("5 000", "4.90", 2, 6996356));
            buttons.put(23, new CoinsButton("10 000", "9.50", 3, 6996357));
            buttons.put(30, new CoinsButton("25 000", "22.50", 4, 6996358));
            buttons.put(31, new CoinsButton("50 000", "42.50", 5, 6996359));
            buttons.put(32, new CoinsButton("100 000", "80.00", 6, 6996361));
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
            return new ItemBuilder(Material.INK_SACK).setDurability(11).setName("§e§lLite ✰").setLore(
                    " ",
                    " §6▪ §eDouble-Jump",
                    " §6▪ §e100ms Ping Range",
                    " §6▪ §eParty of 12 Players",
                    " §6▪ §e7 Name Colors",
                    " ",
                    " §6▪ §fCoins: §e5000 ⛁",
                    " ",
                    CC.translate(player, "confirm_lore")
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getCoins().getCoins() < 5000) {
                // todo open shop menu
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 5000);
                API.getProfileHandler().saveProfile(profile);

                // todo API.getRankHandler().purchaseItem(profile, ShopItem.PRACTICE_LITE);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                player.sendMessage(CC.translate(player, "shop_purchase"));
            }));
        }
    }

    private class PrimeRankButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(14).setName("§6§lPrime ✪").setLore(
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
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 10000);
                API.getProfileHandler().saveProfile(profile);

                //API.getRankHandler().purchaseItem(profile, ShopItem.PRACTICE_PRIME);
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                player.sendMessage(CC.translate(player, "shop_purchase"));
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
                // todo open shop menu
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ShopMenu.this, _ -> {
                profile.getCoins().setCoins(profile.getCoins().getCoins() - 15000);
                profile.setPracticeStatsReset(profile.getPracticeStatsReset() + 1);
                API.getProfileHandler().saveProfile(profile);

                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                player.sendMessage(CC.translate(player, "shop_purchase"));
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
