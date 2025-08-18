package fr.akiramc.bukkit.server.lootbox.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.server.lootbox.placed.IndividualPlacedLootBox;
import fr.akiramc.bukkit.server.lootbox.placed.PlacedLootBox;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.LootBox;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxType;
import fr.akiramc.shared.profile.modules.lootbox.ProfileLootBoxes;
import lombok.AllArgsConstructor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.SimpleDateFormat;
import java.util.*;

@AllArgsConstructor
public class LootBoxMenu extends PaginatedMenu {

    private static final Comparator<LootBox> COMPARATOR = (o1, o2) -> {
        if(o1.getRarity() == o2.getRarity())
            return Long.compare(o1.getReceivedAt(), o2.getReceivedAt());
        return o2.getRarity().ordinal() - o1.getRarity().ordinal();
    };

    private final PlacedLootBox placedLootBox;

    @Override
    public int getGlassColor() {
        return DyeColor.MAGENTA.getData();
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Mes lootboxes";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ProfileLootBoxes lootBoxes = profile.getLootBoxes();

        if(lootBoxes.getLootBoxes().isEmpty()) {
            buttons.put(22, new EmptyButton());
        } else {
            List<LootBox> boxes = new ArrayList<>(lootBoxes.getLootBoxes().values());
            boxes.sort(COMPARATOR);
            for (LootBox lootbox : boxes)
                if(lootbox.getType() == LootBoxType.UHC)
                    buttons.put(buttons.size(), new LootBoxButton(lootbox));
        }

        return buttons;
    }

    @AllArgsConstructor
    private class LootBoxButton extends Button {

        private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        private static final Map<LootBoxRarity, String> RARITY_TEXTURE = Map.of(
            LootBoxRarity.COMMON, "cc1b2f592cfc8d372dcf5fd44eed69dddc64601d7846d72619f70511d8043a89",
            LootBoxRarity.RARE, "8e4ebefefa8cb3c5860ac8412659e123ba154d4b7096c3b123c0d1fca63c9799",
            LootBoxRarity.LEGENDARY, "d4675158c0767ee508c52d52426cef3a2c2b29b7e487c92953a3823f561d06af"
        );

        private final LootBox lootBox;

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {

            ConfirmationMenu confirmationMenu = new ConfirmationMenu(
                    "Ouvrir la lootbox",
                    getItem(player),
                    LootBoxMenu.this,
                    p -> {

                        Profile profile = API.getProfileHandler().getProfile(p.getUniqueId());
                        ProfileLootBoxes lootBoxes = profile.getLootBoxes();

                        if(!lootBoxes.hasLootBox(lootBox.getUniqueId())) {
                            p.sendMessage("§cVous n'avez pas cette lootbox !");
                            return;
                        }

                        LootBox lootBox = lootBoxes.getLootBoxes().get(this.lootBox.getUniqueId());
                        if(!lootBoxes.removeLootBox(lootBox.getUniqueId()))
                            return;

                        PlacedLootBox placedLootBox = LootBoxMenu.this.placedLootBox;
                        if(placedLootBox.isUsed()) {

                            placedLootBox = new IndividualPlacedLootBox(placedLootBox.getLocation(), player, placedLootBox);
                            placedLootBox.spawn();

                        }

                        API.getProfileHandler().saveProfile(profile);
                        placedLootBox.open(p, lootBox);
                        p.playSound(p.getLocation(), Sound.CHEST_OPEN, 1f, 1f);
                    }
            );
            BukkitAPI.getMenuHandler().openMenu(player, confirmationMenu);

        }

        @Override
        public ItemStack getItem(Player player) {

            LootBoxRarity rarity = lootBox.getRarity();
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3)
                    .setName("§d§lLootbox §8(" + rarity.getColor() + rarity.getName() + "§8)")
                    .setLore(
                            "§7Permet d'ouvrir la lootbox",
                            "§7pour obtenir vos récompenses.",
                            "",
                            " §a▪ §fReçu le §b" + DATE_FORMAT.format(new Date(lootBox.getReceivedAt())),
                            "",
                            "§6§l» §eCliquez pour ouvrir"
                    )
                    .setTextureUrl(RARITY_TEXTURE.get(lootBox.getRarity()));

            return builder.toItemStack();
        }

    }

    private static class EmptyButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§cAucune lootbox")
                    .setLore("§7Il n'y aucune lootbox", "§7à afficher").toItemStack();
        }

    }

}
