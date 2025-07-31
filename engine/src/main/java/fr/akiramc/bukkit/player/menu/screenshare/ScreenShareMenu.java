package fr.akiramc.bukkit.player.menu.screenshare;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.anvil.AnvilGUI;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.manage.ManagePlayerMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.screenshare.ScreenShare;
import fr.akiramc.shared.screenshare.ScreenShareHandler;
import fr.akiramc.shared.screenshare.ScreenSharePriority;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class ScreenShareMenu extends GlassMenu {
    private int page = 0;
    private boolean onlyOlinePlayers = false;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "screenshare_list_title", "SS List");
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[] {2, 3, 4, 5, 6, 18, 26, 38, 39, 40, 41, 42}) {
            buttons.put(i, new GlassButton(7));

        }

        ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
        Collection<ScreenShare> screenShares = screenShareHandler.getScreenShares().stream().toList();
        if (onlyOlinePlayers) {
            screenShares = screenShares.stream()
                    .filter(screenShare -> API.getServerHandler().isPlayerOnline(screenShare.getPlayer()))
                    .toList();
        }
        ScreenShareComparator comparator = new ScreenShareComparator();
        List<ScreenShare> highPriorityShares = screenShares.stream()
                .filter(screenShare -> screenShare.getPriority() == ScreenSharePriority.HIGH)
                .sorted(comparator).toList();
        List<ScreenShare> normalPriorityShares = screenShares.stream()
                .filter(screenShare -> screenShare.getPriority() == ScreenSharePriority.NORMAL)
                .sorted(comparator).toList();
        List<ScreenShare> lowPriorityShares = screenShares.stream()
                .filter(screenShare -> screenShare.getPriority() == ScreenSharePriority.LOW)
                .sorted(comparator).toList();

        Set<UUID> uuids = new HashSet<>();
        for (ScreenShare screenShare : screenShares) {
            uuids.add(screenShare.getPlayer());
            uuids.add(screenShare.getFrom());
        }

        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);

        boolean nextPage = false;

        buttons.put(10, new DisplayButton(new ItemBuilder(Material.STAINED_GLASS_PANE).setDurability(14)
                .setName(CC.translateOrDefault(player, "screenshare_high_priority_name", "§c§lHaute Priorité"))
                .setLore(CC.translateOrDefault(player, "screenshare_high_priority_lore", "§7Liste des joueurs en haute priorité"))
                .toItemStack()));
        int slot = 11;
        int pageOffset = 6 * page;
        for (ScreenShare highPriorityShare : highPriorityShares) {
            if (slot >= 17) {
                nextPage = true;
                break;
            }

            if (pageOffset <= 0) {
                String playerName = usernames.get(highPriorityShare.getPlayer());
                String fromName = usernames.get(highPriorityShare.getFrom());
                boolean connected = API.getServerHandler().isPlayerOnline(highPriorityShare.getPlayer());

                buttons.put(slot++, new ScreenShareButton(highPriorityShare, connected, playerName, fromName));
                continue;
            }

            pageOffset--;
        }

        slot = 20;
        pageOffset = 6 * page;
        buttons.put(19, new DisplayButton(new ItemBuilder(Material.STAINED_GLASS_PANE).setDurability(4)
                .setName(CC.translateOrDefault(player, "screenshare_normal_priority_name", "§a§lPriorité Normale"))
                .setLore(CC.translateOrDefault(player, "screenshare_normal_priority_lore", "§7Liste des joueurs en priorité normale"))
                .toItemStack()));
        for (ScreenShare normalPriorityShare : normalPriorityShares) {
            if (slot >= 26) {
                nextPage = true;
                break;
            }

            if (pageOffset <= 0) {
                String playerName = usernames.get(normalPriorityShare.getPlayer());
                String fromName = usernames.get(normalPriorityShare.getFrom());
                boolean connected = API.getServerHandler().isPlayerOnline(normalPriorityShare.getPlayer());

                buttons.put(slot++, new ScreenShareButton(normalPriorityShare, connected, playerName, fromName));
                continue;
            }

            pageOffset--;
        }

        slot = 29;
        pageOffset = 6 * page;
        buttons.put(28, new DisplayButton(new ItemBuilder(Material.STAINED_GLASS_PANE).setDurability(5)
                .setName(CC.translateOrDefault(player, "screenshare_low_priority_name", "§e§lBasse Priorité"))
                .setLore(CC.translateOrDefault(player, "screenshare_low_priority_lore", "§7Liste des joueurs en basse priorité"))
                .toItemStack()));
        for (ScreenShare lowPriorityShare : lowPriorityShares) {
            if (slot >= 35) {
                nextPage = true;
                break;
            }

            if (pageOffset <= 0) {
                String playerName = usernames.get(lowPriorityShare.getPlayer());
                String fromName = usernames.get(lowPriorityShare.getFrom());
                boolean connected = API.getServerHandler().isPlayerOnline(lowPriorityShare.getPlayer());

                buttons.put(slot++, new ScreenShareButton(lowPriorityShare, connected, playerName, fromName));
                continue;
            }

            pageOffset--;
        }

        if (page > 0) {
            buttons.put(18, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    boolean oneSeven = BukkitAPI.isLegacyVersion(player);
                    return new ItemBuilder(oneSeven ? new ItemStack(Material.STAINED_GLASS_PANE) : Heads.PREVIOUS_PAGE.createItemStack(player))
                            .setDurability(oneSeven ? 13 : SkullType.PLAYER.ordinal())
                            .setName(CC.translate(player, "next_page_raw")).toItemStack();
                }

                @Override
                public void clicked(Player player, ClickType clickType) {
                    page--;
                }

                @Override
                public boolean shouldUpdate(Player player, ClickType clickType) {
                    return true;
                }
            });
        }

        if (nextPage) {
            buttons.put(26, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    boolean oneSeven = BukkitAPI.isLegacyVersion(player);
                    return new ItemBuilder(oneSeven ? new ItemStack(Material.STAINED_GLASS_PANE) : Heads.NEXT_PAGE.createItemStack(player))
                            .setDurability(oneSeven ? 11 : SkullType.PLAYER.ordinal())
                            .setName(CC.translate(player, "next_page_raw")).toItemStack();
                }

                @Override
                public void clicked(Player player, ClickType clickType) {
                    page++;
                }

                @Override
                public boolean shouldUpdate(Player player, ClickType clickType) {
                    return true;
                }
            });
        }

        buttons.put(8, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.HOPPER).setName(CC.translateOrDefault(player, "screenshare_filter_name", "§a§lFiltrer la Liste")).setLore(
                        CC.translateOrDefault(player, "screenshare_filter_lore_1", "§7Permet de n'afficher que les"),
                        CC.translateOrDefault(player, "screenshare_filter_lore_2", "§7joueurs connectés."),
                        " ",
                        " " + (!onlyOlinePlayers ? "§2" : "§8") + "▪ " + (!onlyOlinePlayers ? "§a" : "§7") + CC.translateOrDefault(player, "screenshare_filter_show_all", "Afficher tous les joueurs"),
                        " " + (onlyOlinePlayers ? "§2" : "§8") + "▪ " + (onlyOlinePlayers ? "§a" : "§7") + CC.translateOrDefault(player, "screenshare_filter_show_online", "Afficher les joueurs connectés"),
                        " ",
                        CC.translateOrDefault(player, "screenshare_filter_click", "§6§l» §eCliquez pour changer le filtre")
                ).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                onlyOlinePlayers = !onlyOlinePlayers;
                player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            }

            @Override
            public boolean shouldUpdate(Player player, ClickType clickType) {
                return true;
            }
        });

        return buttons;
    }

    @Override
    public int getSize() {
        return 5 * 9;
    }

    @Override
    public int getGlassColor() {
        return 15;
    }

    @RequiredArgsConstructor
    private class ScreenShareButton extends Button {
        private final ScreenShare screenShare;
        private final boolean connected;
        private final String playerName;
        private final String fromName;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(playerName);

            ChatColor color = connected ? ChatColor.GREEN : ChatColor.RED;

            builder.setName(color + playerName);

            List<String> lore = new ArrayList<>(List.of(
                    CC.translateOrDefault(player, "screenshare_player_lore_1", "§7Cliquez pour voir les informations"),
                    CC.translateOrDefault(player, "screenshare_player_lore_2", "§7de ce joueur."),
                    "",
                    " " + color + "▪ " + CC.translateOrDefault(player, "screenshare_added_by", "§fAjouté par: {0}", color + fromName),
                    " " + color + "▪ " + CC.translateOrDefault(player, "screenshare_date", "§fDate: {0}", color + TimeUtil.formatDate(screenShare.getAddedAt())),
                    " " + color + "▪ " + CC.translateOrDefault(player, "screenshare_priority", "§fPriorité: {0}", CC.translate(player, screenShare.getPriority().getTranslationKey()))
            ));

            if (screenShare.getNote() != null) {
                List<String> noteLines = screenShare.getNote().lines()
                        .flatMap(line -> wrapLine(line).stream())
                        .collect(Collectors.toCollection(LinkedList::new));
                lore.add(" " + color + "▪ " + CC.translateOrDefault(player, "screenshare_note", "§fNote: {0}", "§a" + noteLines.getFirst()));
                for (int i = 1; i < noteLines.size(); i++) {
                    lore.add("          §a" + noteLines.get(i));
                }
            } else {
                lore.add(" " + color + "▪ " + CC.translateOrDefault(player, "screenshare_note", "§fNote: {0}", CC.translateOrDefault(player, "screenshare_no_note", "§cAucune")));
            }

            lore.addAll(List.of(
                    "",
                    CC.translateOrDefault(player, "screenshare_action_manage", "§6§l» §eClic-Droit: §fGérer le joueur"),
                    CC.translateOrDefault(player, "screenshare_action_priority", "§6§l» §eClic-Gauche: §fChanger la priorité"),
                    CC.translateOrDefault(player, "screenshare_action_note", "§6§l» §eShift-Clic: §fChanger la note"),
                    CC.translateOrDefault(player, "screenshare_action_delete", "§6§l» §cTouche-drop: §fSupprimer")
            ));

            builder.setLore(lore);
            return builder.toItemStack();
        }

        private List<String> wrapLine(String line) {
            List<String> result = new ArrayList<>();
            String[] words = line.split(" ");
            StringBuilder current = new StringBuilder();

            for (String word : words) {
                if (current.length() + word.length() + 1 > 20) {
                    result.add(current.toString());
                    current = new StringBuilder(word);
                } else {
                    if (!current.isEmpty()) current.append(" ");
                    current.append(word);
                }
            }

            if (!current.isEmpty()) {
                result.add(current.toString());
            }

            return result;
        }


        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().loadProfile(screenShare.getPlayer());
            if (profile == null) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unexistant_player", playerName));
                return;
            }

            if (clickType == ClickType.SHIFT_LEFT || clickType == ClickType.SHIFT_RIGHT) {
                new AnvilGUI.Builder()
                        .onComplete((p, text) -> {
                            ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
                            screenShare.setNote(text.isEmpty() ? null : text);
                            screenShareHandler.saveScreenShare(screenShare);
                            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
                            BukkitAPI.getMenuHandler().openMenu(player, ScreenShareMenu.this);
                            return AnvilGUI.Response.close();
                        })
                        .title(CC.translateOrDefault(player, "screenshare_add_note_title", "Ajouter une note"))
                        .text(screenShare.getNote() == null ? CC.translateOrDefault(player, "screenshare_note_placeholder", "Note") : screenShare.getNote())
                        .plugin(BukkitAPI.getPlugin())
                        .open(player);
                return;
            }

            if (clickType == ClickType.DROP) {
                ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
                screenShareHandler.removeScreenShare(screenShare);
                player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
                return;
            }

            if (clickType == ClickType.LEFT) {
                ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
                ScreenSharePriority priority = screenShare.getPriority();
                screenShare.setPriority(priority.getNext());
                screenShareHandler.saveScreenShare(screenShare);
                player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
                return;
            }

            Guild guild = profile.getGuild();
            if (guild == null && profile.getGuildId() != null) {
                guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ManagePlayerMenu(BukkitEngine.getInstance(), profile, guild, ScreenShareMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType == ClickType.LEFT || clickType == ClickType.DROP;
        }
    }
}
