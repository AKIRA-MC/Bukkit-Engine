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
        return "Modifications " + punishment.getId().toString().substring(0, 6);
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (!viewing) {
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
        return Map.of(4, new DisplayButton(PunishmentListMenu.getPunishmentItem(punishment, false, viewing)));
    }

    @RequiredArgsConstructor
    private static class PunishmentModificationButton extends Button {
        private final PunishmentModification modification;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.WATCH).setName("§e§lModification " + modification.getId().toString().substring(0, 6)).setLore(
                    "§8┃ Information",
                    " §8» §7Raison: §a" + modification.getReason(),
                    " §8» §7Éxécuteur: §a" + API.getProfileHandler().getUsername(modification.getModifier()),
                    " §8» §7Date: §a" + TimeUtil.formatDate(modification.getCreationTime()),
                    " §8» §7Durée: §a" + TimeUtil.compactedDuration(modification.getLastDuration()) + " §7> §a" +
                            TimeUtil.compactedDuration(modification.getNewDuration())
            ).toItemStack();
        }
    }

    private class AddModificationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§a§lModifier la Sanction").setLore(
                    "§7Vous pouvez §emodifier§f la sanction",
                    "§7pour §aajouter§7 ou §cretirer§7 du temps",
                    "§7de sanction",
                    " ",
                    "§6§l» §eClique pour modifier la sanction"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (!punishment.isValid()) {
                player.sendMessage(CC.prefix("§cImpossible de modifier une sanction qui a expiré.", CC.AKIRA_PREFIX));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new EditPunishmentMenu(ViewPunishmentModificationsMenu.this, punishment));
        }
    }
}
