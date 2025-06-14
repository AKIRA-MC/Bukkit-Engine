package fr.akiramc.bukkit.player.menu.alts;

import com.hazelcast.query.impl.predicates.MultiPartitionPredicateImpl;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.ip.IPHandler;
import fr.akiramc.shared.ip.alt.Alt;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@RequiredArgsConstructor
public class AltsListMenu extends PaginatedMenu {
    public static final SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("MMM dd, yyyy");
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm");

    private final Menu oldMenu;
    private final Profile profile;
    private AltProfile altProfile = null;

    private boolean showUnlinked = false;

    private final Map<UUID, List<Punishment>> punishmentsCache = new HashMap<>();

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{2, 3, 4, 5, 6, 18, 26, 38, 39, 41, 42}) {
            buttons.put(i, new GlassButton(15));
        }

        buttons.put(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.HOPPER).setName(CC.translate(player, "grid_accounts_menu_filter_title"))
                        .setLore(CC.translateList(player, "grid_accounts_menu_filter_lore"))
                        .addLoreLine(" ")
                        .addLoreLine(
                                " " + (showUnlinked ? "§8" : "§2") + "▪ " + (showUnlinked ? "§7" : "§a") + CC.translate(player, "grid_accounts_menu_filter_lore_1")
                        ).addLoreLine(
                                " " + (showUnlinked ? "§2" : "§8") + "▪ " + (showUnlinked ? "§a" : "§7") + CC.translate(player, "grid_accounts_menu_filter_lore_2")
                        ).addLoreLine(" ").addLoreLine(CC.translate(player, "grid_accounts_menu_click_me"))
                        .toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                showUnlinked = !showUnlinked;
            }

            @Override
            public boolean shouldUpdate(Player player, ClickType clickType) {
                return true;
            }
        });

        return buttons;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getIpHandler().loadAltProfile(profile.getUniqueId(), altProfile1 -> {
            this.altProfile = altProfile1;
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));

            API.getExecutorService().execute(() -> {
                for (Alt alt : altProfile1.getAlts()) {
                    punishmentsCache.put(alt.getTargetId(), API.getPunishmentHandler().getActivePunishments(alt.getTargetId(), PunishmentType.BAN));
                }
            });

        });
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "grid_accounts_menu_title");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (altProfile == null) {
            return buttons;
        }

        List<Alt> normalAlts = new ArrayList<>();
        List<Alt> unlinkedAlts = new ArrayList<>();

        for (Alt alt : altProfile.getAlts()) {
            if (alt.isUnlinked()) {
                if (showUnlinked) {
                    unlinkedAlts.add(alt);
                }
            } else {
                normalAlts.add(alt);
            }
        }

        int index = 0;
        for (Alt alt : normalAlts) {
            buttons.put(index++, new AltButton(alt));
        }

        if (!unlinkedAlts.isEmpty()) {
            buttons.put(index++, new GlassButton(14));
        }

        for (Alt alt : unlinkedAlts) {
            buttons.put(index++, new AltButton(alt));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class AltButton extends Button {
        private final Alt alt;

        @Override
        public ItemStack getItem(Player player) {
            String name = API.getProfileHandler().getUsername(alt.getTargetId());
            Punishment practiceBan = punishmentsCache.get(alt.getTargetId()).stream()
                    .filter(punishment -> punishment.getServerType() == BukkitServerType.PRACTICE).findFirst().orElse(null);

            Punishment uhcBan = punishmentsCache.get(alt.getTargetId()).stream()
                    .filter(punishment -> punishment.getServerType() == BukkitServerType.UHC).findFirst().orElse(null);

            List<String> lore = CC.translateList(player, "grid_accounts_menu_lore",
                    altProfile.getLastIp().getIp() + " (" + SIMPLE_DATE_FORMAT.format(new Date(altProfile.getLastIp().getDate())) + ")",
                    altProfile.getLastIp().getIsp(),
                    altProfile.getLastIp().getCountry(),
                    altProfile.getLastIp().getRegion().replace("Î", "I"),
                    altProfile.getLastIp().getCity(),
                    DATE_FORMAT.format(new Date(alt.getDate())),
                    alt.getLinkedIp().getIp()
            );
            if (practiceBan != null) {
                lore.add(CC.translate(player, "grid_accounts_menu_lore_practice", practiceBan.getReason()));
            }
            if (uhcBan != null) {
                lore.add(CC.translate(player, "grid_accounts_menu_lore_uhc", uhcBan.getReason()));
            }

            if (alt.getCount() > 0) {
                lore.add(CC.translate(player, "grid_accounts_menu_lore_unlinks", String.valueOf(alt.getCount())));
            }

            if (alt.isUnlinked()) {
                lore.add(" ");
                lore.addAll(CC.translateList(player, "grid_accounts_menu_unlinked",
                        API.getProfileHandler().getUsername(alt.getUnlinkedBy()),
                        DATE_FORMAT.format(new Date(alt.getUnlinkedDate()))));
            }

            lore.add(" ");
            lore.addAll(CC.translateList(player, "grid_accounts_menu_lore_end"));

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setLore(lore)
                    .setName((practiceBan != null || uhcBan != null ? "§c" : "§6") + "§l" + name).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile viewingProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!viewingProfile.getRanks().hasPermission(RankWeight.RESP)) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                return;
            }

            if (clickType == ClickType.LEFT) {
                API.getProfileHandler().loadProfile(alt.getTargetId(), profile -> {
                    if (profile == null) {
                        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unexistant_player", API.getProfileHandler().getUsername(alt.getTargetId())));
                        return;
                    }

                    Guild guild = profile.getGuild();
                    if (guild == null && profile.getGuildId() != null) {
                        guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
                    }

                    BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(BukkitEngine.getInstance(), profile, guild, AltsListMenu.this));
                });
                return;
            }

            if (clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "grid_accounts_menu_remove_grid"), this.getItem(player),
                        AltsListMenu.this, _ -> {
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                    IPHandler ipHandler = API.getIpHandler();
                    ipHandler.unlinkAlt(altProfile, alt.getTargetId(), player.getUniqueId());
                    ipHandler.loadAltProfile(alt.getTargetId(), altProfile1 ->
                            ipHandler.unlinkAlt(altProfile1, altProfile.getUniqueId(), player.getUniqueId()));
                }));
            }
        }
    }
}
