package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentModification;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class PunishmentListMenu extends PaginatedMenu {
    private final UUID uniqueId;
    private final String username;
    private final Menu oldMenu;
    private final boolean viewing;
    private List<Punishment> punishments = null;

    public PunishmentListMenu(Menu oldMenu, String username, UUID uniqueId, boolean viewing) {
        this.uniqueId = uniqueId;
        this.username = username;
        this.oldMenu = oldMenu;
        this.viewing = viewing;
    }

    public static ItemStack getPunishmentItem(Punishment punishment, boolean showLore, boolean viewing) {
        PunishmentType type = punishment.getType();
        Material material = switch (type) {
            case BAN -> Material.IRON_FENCE;
            case MUTE -> Material.BOOK_AND_QUILL;
            case KICK -> Material.ARROW;
            default -> Material.NAME_TAG;
        };

        String executorName = punishment.getExecutor() == null ? "Console" : API.getProfileHandler().getUsername(punishment.getExecutor());
        List<String> lore = new ArrayList<>(List.of(
                " ",
                "§8┃ Informations:",
                " §8» §7Type: §b" + type.getName(),
                " §8» §7Éxécuteur: §b" + executorName,
                " §8» §7Date: §b" + TimeUtil.formatDate(punishment.getCreationTime()),
                " §8» §7Raison: §b" + punishment.getReason(),
                " §8» §7Modifications: §b" + punishment.getModifications().size()
        ));
        if (punishment.getType().isDuration()) {
            lore.add(" §8» §7Durée: §b" + TimeUtil.compactedDuration(punishment.getDuration()));
            if (punishment.getDuration() != -1) {
                lore.add(" §8» §7Expiration: §b" + TimeUtil.formatDate(punishment.getExpirationDate()));
            }
        }

        if (!punishment.getModifications().isEmpty()) {
            PunishmentModification lastModification = punishment.getModifications().get(punishment.getModifications().size() - 1);
            lore.add(" ");
            lore.add("§8┃ Dernière Modification:");
            lore.add(" §8» §7Raison: §b" + lastModification.getReason());
            lore.add(" §8» §7Éxécuteur: §b" + API.getProfileHandler().getUsername(lastModification.getModifier()));
            lore.add(" §8» §7Date: §b" + TimeUtil.formatDate(lastModification.getCreationTime()));
            lore.add(" §8» §7Durée: §b" + TimeUtil.compactedDuration(lastModification.getLastDuration()) + " §7> §a" +
                    TimeUtil.compactedDuration(lastModification.getNewDuration()));
        }
        if (viewing) {
            lore.add(" ");
            lore.add("§6§l» §eAccéder aux modifications");
        } else if (showLore) {
            lore.add(" ");
            lore.add("§6§l» §eClic-droit: §aModifier");
            lore.add("§6§l» §eTouche-drop: §cSupprimer");
        }

        return new ItemBuilder(material).setName("§6§lSanction " + punishment.getId().toString().substring(0, 4)).setLore(lore).toItemStack();
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getExecutorService().execute(() -> {
            Collection<Punishment> loadedPunishments = API.getPunishmentHandler().getPunishments(uniqueId);
            punishments = new ArrayList<>();

            if (loadedPunishments != null) {
                punishments.addAll(loadedPunishments);
            }

            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
        });
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Sanctions";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (punishments != null) {
            if (punishments.isEmpty()) {
                buttons.put(10, new EmptyButton());
                return buttons;
            }

            List<Punishment> orderedPunishments = new ArrayList<>(punishments);
            orderedPunishments.sort(Comparator.comparingLong(Punishment::getCreationTime).reversed());
            for (Punishment punishment : orderedPunishments) {
                buttons.put(buttons.size(), new PunishmentButton(punishment));
            }
        }

        return buttons;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !player.getUniqueId().equals(uniqueId);
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Le joueur §b" + username + " §7ne");
                lore.add("§7possède aucune sanction.");
            } else {
                lore.add("§7Tu ne possédes aucune");
                lore.add("§7sanction.");
            }

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucune Sanction").setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PunishmentButton extends Button {
        private final Punishment punishment;

        @Override
        public ItemStack getItem(Player player) {
            return getPunishmentItem(punishment, true, viewing);
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (viewing) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(PunishmentListMenu.this, punishment, true));
                return;
            }

            if (clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(PunishmentListMenu.this, punishment, false));
            } else if (clickType == ClickType.DROP) {
                Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                if (!profile.getRanks().hasPermission(RankWeight.RESP)) {
                    player.sendMessage(CC.prefix("§cTu n'as pas la permission de supprimer une sanction.", CC.AKIRA_PREFIX));
                    return;
                }

                if (punishment.getReason().equals("Blacklist")) {
                    player.sendMessage(CC.prefix("Pas d'unbl désolé poto", CC.AKIRA_PREFIX));
                    return;
                }

                API.getPunishmentHandler().removePunishment(punishment);
                punishments.remove(punishment);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            if (viewing) {
                return false;
            }

            return clickType == ClickType.DROP;
        }
    }
}
