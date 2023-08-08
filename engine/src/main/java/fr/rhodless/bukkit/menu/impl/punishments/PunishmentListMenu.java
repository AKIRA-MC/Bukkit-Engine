package fr.rhodless.bukkit.menu.impl.punishments;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.punishment.PunishmentModification;
import fr.rhodless.shared.punishment.PunishmentType;
import fr.rhodless.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class PunishmentListMenu extends PaginatedMenu {
    private final String username;
    private final List<Punishment> punishments;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Casier de " + username;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<Punishment> orderedPunishments = new ArrayList<>(punishments);
        orderedPunishments.sort(Comparator.comparingLong(Punishment::getCreationTime).reversed());
        for (Punishment punishment : orderedPunishments) {
            buttons.put(buttons.size(), new PunishmentButton(punishment));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (punishments.isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Sanction").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§csanction à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PunishmentButton extends Button {
        private final Punishment punishment;

        @Override
        public ItemStack getItem(Player player) {
            return getPunishmentItem(punishment, true);
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(PunishmentListMenu.this, punishment));
            } else if (clickType == ClickType.DROP) {
                API.getPunishmentHandler().removePunishment(punishment);

                punishments.remove(punishment);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType == ClickType.DROP;
        }
    }

    public static ItemStack getPunishmentItem(Punishment punishment, boolean showLore) {
        PunishmentType type = punishment.getType();
        Material material = switch (type) {
            case BAN -> Material.IRON_FENCE;
            case MUTE -> Material.BOOK_AND_QUILL;
            case KICK -> Material.ARROW;
            default -> Material.REDSTONE_TORCH_ON;
        };

        String executorName = punishment.getExecutor() == null ? "Console" : API.getProfileHandler().getUsername(punishment.getExecutor());
        List<String> lore = new ArrayList<>(List.of(
                " ",
                "§8┃ §7Informations :",
                " §8» §7Type : §a" + type.getName(),
                " §8» §7Éxécuteur : §a" + executorName,
                " §8» §7Raison : §a" + punishment.getReason(),
                " §8» §7Modifications : §a" + punishment.getModifications().size()
        ));
        if (punishment.getType().isDuration()) {
            lore.add(" §8» §7Durée : §a" + TimeUtil.compactedDuration(punishment.getDuration()));
            lore.add(" §8» §7Expiration : §a" + TimeUtil.formatDate(punishment.getExpirationDate()));
        }

        if (!punishment.getModifications().isEmpty()) {
            PunishmentModification lastModification = punishment.getModifications().get(punishment.getModifications().size() - 1);
            lore.add(" ");
            lore.add("§8┃ §7Dernière Modification :");
            lore.add(" §8» §7Raison : §a" + lastModification.getReason());
            lore.add(" §8» §7Éxécuteur : §a" + API.getProfileHandler().getUsername(lastModification.getModifier()));
            lore.add(" §8» §7Date : §a" + TimeUtil.formatDate(lastModification.getCreationTime()));
            lore.add(" §8» §7Durée : §a" + TimeUtil.compactedDuration(lastModification.getLastDuration()) + " §7> §a" + TimeUtil.compactedDuration(lastModification.getNewDuration()));
        }
        if (showLore) {
            lore.add(" ");
            lore.add("§6§l» §eClic-droit : §aModifier");
            lore.add("§6§l» §eTouche-drop : §cSupprimer");
        }

        return new ItemBuilder(material).setName("§e§lSanction " + punishment.getId().toString().substring(0, 6)).setLore(lore).toItemStack();
    }
}
