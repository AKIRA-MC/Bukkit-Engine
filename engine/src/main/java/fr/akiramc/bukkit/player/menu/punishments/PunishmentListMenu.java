package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentModification;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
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

    public static ItemStack getPunishmentItem(Punishment punishment, boolean showLore, boolean viewing, Player player, boolean reduced) {
        PunishmentType type = punishment.getType();
        Material material = switch (type) {
            case BAN -> punishment.getServerType() == BukkitServerType.PRACTICE ? Material.COMPASS : Material.GOLDEN_APPLE;
            case MUTE -> Material.BOOK_AND_QUILL;
            case KICK -> Material.ARROW;
        };

        String executorName = punishment.getExecutor() == null ? "Console" : API.getProfileHandler().getUsername(punishment.getExecutor());
        List<String> lore = new ArrayList<>();
        lore.add(" ");
        String typeName = type == PunishmentType.BAN ? (punishment.getServerType() == BukkitServerType.PRACTICE ? "Practice Ban" : "UHC Ban") : type.getName();
        lore.addAll(CC.translateList(player, "punishments_lore", typeName, TimeUtil.formatDate(punishment.getCreationTime()),
                API.getProfileHandler().getUsername(punishment.getPlayer()), punishment.getReason()));
        if (reduced) {
            lore.remove(1);
        }

        //Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        //if (profile.getRanks().isModerator()) { todo: uncomment maybe?
        lore.add(CC.translate(player, "punishments_executor", executorName));
        //}

        if (punishment.getType().isDuration()) {
            lore.add(CC.translate(player, "punishments_lore_duration", TimeUtil.compactedDuration(punishment.getDuration())));
            if (punishment.getDuration() != -1) {
                lore.add(CC.translate(player, "punishments_lore_expiration", TimeUtil.formatDate(punishment.getExpirationDate())));
            }
        }

        if (!punishment.getModifications().isEmpty()) {
            PunishmentModification lastModification = punishment.getModifications().getLast();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "punishments_lore_modification", lastModification.getReason(),
                    TimeUtil.formatDate(lastModification.getCreationTime()), TimeUtil.compactedDuration(lastModification.getLastDuration()),
                    TimeUtil.compactedDuration(lastModification.getNewDuration())));
        }

        lore.add(" ");
        if (punishment.isInvalid()) {
            lore.add(CC.translate(player, "deleted_punishment"));
        } else {
            if (viewing) {
                lore.addAll(CC.translateList(player, "punishments_lore_viewing"));
            } else if (showLore) {
                lore.addAll(CC.translateList(player, "punishments_lore_editing"));
            }
        }

        String name = CC.translate(player, "punishments_item_title", punishment.getId().toString().substring(0, 4));
        if (punishment.isInvalid()) {
            lore.replaceAll(s -> s.replace("§b", "§c"));
            name = name.replace("§6", "§4");
        }

        ItemStack item = new ItemBuilder(material).setAmount(punishment.isInvalid() ? 0 : 1).setLore(lore).setName(name).toItemStack();
        if (punishment.isInvalid()) {
            NBTTagCompound lunarTag = new NBTTagCompound();
            lunarTag.setString("glint", "#AA0000");

            net.minecraft.server.v1_8_R3.ItemStack nmsItem = CraftItemStack.asNMSCopy(item);
            NBTTagCompound tag = (nmsItem.hasTag()) ? nmsItem.getTag() : new NBTTagCompound();

            tag.set("lunar", lunarTag);
            item = CraftItemStack.asBukkitCopy(nmsItem);
        }
        return item;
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
        return CC.translate(player, "punishments_title");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (punishments != null) {
            if (punishments.stream().filter(it -> {
                if (viewing) {
                    return !it.isInvalid();
                }

                return true;
            }).toList().isEmpty()) {
                buttons.put(10, new EmptyButton());
                return buttons;
            }

            List<Punishment> orderedPunishments = new ArrayList<>(punishments);
            orderedPunishments.sort(Comparator.comparingLong(Punishment::getCreationTime).reversed());
            for (Punishment punishment : orderedPunishments) {
                if (viewing && punishment.isInvalid()) {
                    continue;
                }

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
                lore.addAll(CC.translateList(player, "punishments_empty_other", username));
            } else {
                lore.addAll(CC.translateList(player, "punishments_empty_self"));
            }

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "punishments_empty")).setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PunishmentButton extends Button {
        private final Punishment punishment;

        @Override
        public ItemStack getItem(Player player) {
            return getPunishmentItem(punishment, true, viewing, player, false);
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (viewing) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(PunishmentListMenu.this, punishment, true));
                return;
            }

            if (clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(PunishmentListMenu.this, punishment, false));
            } else if (clickType == ClickType.DROP || clickType == ClickType.CONTROL_DROP) {
                Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                if (!profile.getRanks().hasPermission(RankWeight.RESP)) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                    return;
                }

                if (clickType == ClickType.DROP) {
                    BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "delete_ban_confirmation"),
                            getItem(player), PunishmentListMenu.this, player1 -> {
                        punishment.setValid(false);
                        API.getPunishmentHandler().updatePunishment(punishment);
                        player1.playSound(player1.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);

                        punishments.clear();
                        alreadyRequested = false;
                        BukkitAPI.getMenuHandler().openMenu(player1, PunishmentListMenu.this);
                    }));
                } else {
                    if (!profile.getRanks().hasPermission(1000)) {
                        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                        return;
                    }

                    BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Force " + CC.translate(player, "delete_ban_confirmation"),
                            getItem(player), PunishmentListMenu.this, player1 -> {
                        API.getPunishmentHandler().removePunishment(punishment);
                        player1.playSound(player1.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);

                        punishments.clear();
                        alreadyRequested = false;
                        BukkitAPI.getMenuHandler().openMenu(player1, PunishmentListMenu.this);
                    }));
                }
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
