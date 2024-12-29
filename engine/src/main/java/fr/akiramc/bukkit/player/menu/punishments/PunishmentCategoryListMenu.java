package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.punishments.PunishmentCategory;
import fr.akiramc.bukkit.punishments.PunishmentTable;
import fr.akiramc.bukkit.punishments.QuickPunishment;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class PunishmentCategoryListMenu extends PaginatedMenu {
    private final BukkitEngine bukkitEngine;

    private final Menu oldMenu;
    private final Profile targetProfile;
    private final PunishmentCategory category;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "SS " + targetProfile.getName();
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 3;
        for (PunishmentCategory value : PunishmentCategory.values()) {
            buttons.put(i++, new PunishmentCategoryButton(value));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return buttons;
        }

        if (!profile.getRanks().hasPermission(category.getRequiredRank())) {
            buttons.put(7, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "punish_empty"))
                            .setLore(CC.translateList(player, "punish_empty_lore")).toItemStack();
                }
            });
            return buttons;
        }
        for (PunishmentTable punishmentTable : PunishmentTable.values()) {
            if (punishmentTable.getCategory().equals(category)) {
                buttons.put(buttons.size(), new PunishmentButton(punishmentTable));
            }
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

            ItemBuilder itemBuilder = new ItemBuilder(value.getDisplayItem()).setAmount(size)
                    .setLore(CC.translateList(player, "punish_category_lore", CC.translate(player, value.getName())))
                    .setName("§e§l" + CC.translate(player, value.getName()) + (value.equals(category) ? " " + CC.translate(player, "punish_already_selected") : ""));
            itemBuilder.addLoreLine(" ");
            itemBuilder.hideItemFlags();

            if (value.equals(category)) {
                itemBuilder.addLoreLine(CC.translate(player, "click_me_disabled"));
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1).hideItemFlags();
            } else {
                itemBuilder.addLoreLine(CC.translate(player, "click_me"));
                itemBuilder.removeEnchantment(Enchantment.DURABILITY);
            }

            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentCategoryListMenu(bukkitEngine, oldMenu, targetProfile, value));
        }
    }

    @RequiredArgsConstructor
    public class PunishmentButton extends Button {
        private final PunishmentTable punishmentTable;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(punishmentTable.getDisplayItem()).setName("§6§l" + CC.translate(player, punishmentTable.getName()))
                    .setLore(CC.translateList(player, "punish_lore", targetProfile.getName(), CC.translate(player, punishmentTable.getName())))
                    .addLoreLine(" ").addLoreLine(CC.translate(player, "click_me")).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            Collection<Punishment> targetPunishments = API.getPunishmentHandler().getPunishments(targetProfile.getUniqueId());
            int punishmentsSize = (int) targetPunishments.stream()
                    .filter(punishment -> punishment.getReason().equals(punishmentTable.getName()))
                    .count();
            int tableSize = punishmentTable.getQuickPunishments().size();
            QuickPunishment punishment;
            if (punishmentTable.isDisabled()) {
                punishment = new QuickPunishment(PunishmentType.BAN, -2L, -2L);
            } else {
                punishment = punishmentTable.getQuickPunishments().get(punishmentsSize >= tableSize ? tableSize - 1 : punishmentsSize);
            }

            if (punishment.getExtension() != 0L) {
                BukkitAPI.getMenuHandler().openMenu(player, new PunishmentDurationMenu(bukkitEngine,
                        PunishmentCategoryListMenu.this, targetProfile, punishmentTable, punishment));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("SS " + targetProfile.getName(), getItem(player),
                    PunishmentCategoryListMenu.this, player1 -> bukkitEngine.getPunishmentHandler()
                    .handlePunishmentConfirmation(player1, targetProfile, punishmentTable, punishment, punishment.getDuration())));
        }
    }
}
