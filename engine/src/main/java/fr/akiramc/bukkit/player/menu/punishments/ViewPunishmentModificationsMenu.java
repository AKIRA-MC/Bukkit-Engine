package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentModification;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class ViewPunishmentModificationsMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;
    private final Punishment punishment;
    private final boolean viewing;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "punishments_edits_title", punishment.getId().toString().substring(0, 6));
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (!viewing && punishment.isValid()) {
            buttons.put(0, new AddModificationButton());
        }

        List<PunishmentModification> orderedModifications = new ArrayList<>(punishment.getModifications());
        orderedModifications.sort(Comparator.comparingLong(PunishmentModification::getCreationTime).reversed());
        Collections.reverse(orderedModifications);

        for (PunishmentModification punishmentModification : orderedModifications) {
            buttons.put(buttons.size(), new PunishmentModificationButton(punishmentModification));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new DisplayButton(PunishmentListMenu.getPunishmentItem(punishment, false, viewing, player)));
    }

    @RequiredArgsConstructor
    private static class PunishmentModificationButton extends Button {
        private final PunishmentModification modification;

        @Override
        public ItemStack getItem(Player player) {
            String title = CC.translate(player, "punishments_edits_title", modification.getId().toString().substring(0, 6));
            return new ItemBuilder(Material.WATCH).setName("§6§l" + title).setLore(CC.translateList(player, "punishments_edits_lore",
                    modification.getReason(),
                    API.getProfileHandler().getUsername(modification.getModifier()),
                    TimeUtil.formatDate(modification.getCreationTime()),
                    TimeUtil.compactedDuration(modification.getLastDuration()),
                    TimeUtil.compactedDuration(modification.getNewDuration())
            )).toItemStack();
        }
    }

    private class AddModificationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName(CC.translate(player, "punishments_edits_edit"))
                    .setLore(CC.translateList(player, "punishments_edits_edit_lore")).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditPunishmentMenu(ViewPunishmentModificationsMenu.this, punishment));
        }
    }
}
