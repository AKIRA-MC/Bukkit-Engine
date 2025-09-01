package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentModification;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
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
        return Map.of(4, new DisplayButton(PunishmentListMenu.getPunishmentItem(punishment, false, viewing, player, false)));
    }

    @RequiredArgsConstructor
    private class PunishmentModificationButton extends Button {
        private final PunishmentModification modification;

        @Override
        public ItemStack getItem(Player player) {
            String title = CC.translate(player, "punishments_edits_title", modification.getId().toString().substring(0, 6));
            ItemBuilder itemBuilder = new ItemBuilder(Material.WATCH).setName("§6§l" + title).setLore(CC.translateList(player, "punishments_edits_lore",
                    modification.getReason(),
                    TimeUtil.formatDate(modification.getCreationTime()),
                    TimeUtil.compactedDuration(modification.getLastDuration()),
                    TimeUtil.compactedDuration(modification.getNewDuration())
            ));
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            //if (profile.getRanks().isModerator()) { todo: uncomment maybe?
                itemBuilder.addLoreLine(CC.translate(player, "punishments_executor", API.getProfileHandler().getUsername(modification.getModifier())));
            //}
            boolean lastModification = punishment.getModifications().getLast()
                    .equals(modification);
            if (lastModification && !viewing && profile.getRanks().hasPermission(RankWeight.SENIOR_MOD)) {
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translate(player, "punishments_edits_delete"));
            }

            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.DROP) {
                boolean lastModification = punishment.getModifications().getLast()
                        .equals(modification);
                Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                if (viewing || !profile.getRanks().hasPermission(RankWeight.SENIOR_MOD)) {
                    return;
                }

                if (lastModification) {
                    BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), ViewPunishmentModificationsMenu.this,
                            _ -> {
                                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                                punishment.removeModification(modification.getId());
                                punishment.setDuration(modification.getLastDuration());
                                API.getPunishmentHandler().updatePunishment(punishment);
                            }));
                }
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType == ClickType.DROP;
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
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (viewing || !profile.getRanks().hasPermission(RankWeight.SENIOR_MOD)) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new EditPunishmentMenu(ViewPunishmentModificationsMenu.this, punishment));
        }
    }
}
