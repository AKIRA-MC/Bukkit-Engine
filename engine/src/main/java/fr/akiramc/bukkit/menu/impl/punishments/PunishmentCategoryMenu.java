package fr.akiramc.bukkit.menu.impl.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.punishments.PunishmentCategory;
import fr.akiramc.bukkit.punishments.PunishmentTable;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PunishmentCategoryMenu extends SmallPaginatedMenu {
    private final Profile profile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "SS " + profile.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (PunishmentCategory value : PunishmentCategory.values()) {
            buttons.put(buttons.size(), new PunishmentCategoryButton(value));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class PunishmentCategoryButton extends Button {
        private final PunishmentCategory value;

        @Override
        public ItemStack getItem(Player player) {
            int size = (int) Arrays.stream(PunishmentTable.values())
                    .filter(punishmentTable -> punishmentTable.getCategory().equals(value))
                    .count();

            return new ItemBuilder(value.getDisplayItem()).setName("§e§l" + value.getName()).setLore(
                    "§fPermet de voir la liste des §csanctions",
                    "§fliées à la catégorie §e" + value.getName() + ".",
                    " ",
                    " §8» §7Taille : §e" + size,
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentCategoryListMenu(PunishmentCategoryMenu.this, profile, value));
        }
    }
}
