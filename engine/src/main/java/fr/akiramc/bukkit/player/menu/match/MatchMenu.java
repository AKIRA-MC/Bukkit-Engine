package fr.akiramc.bukkit.player.menu.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.ModeUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mongo.collections.MatchCollection;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class MatchMenu extends PaginatedMenu {
    private final Profile profile;
    private final Menu oldMenu;

    private Mode modeFilter = null;
    private final List<Mode> modes = new ArrayList<>();

    private boolean requesting = false;
    private final Map<Integer, List<MatchData<?>>> matches = new HashMap<>();

    private int pages = -1;

    public MatchMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
    }

    public MatchMenu(Menu oldMenu, Profile profile, Mode modeFilter) {
        this(oldMenu, profile);
        this.modeFilter = modeFilter;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getModeHandler().getModes().stream().filter(mode -> !mode.isInvisible() && mode.getStatistics().getMatchClass() != null).sorted(Comparator.comparingInt(Mode::getPriority)).forEach(modes::add);

        MatchCollection matchCollection = ClientAPI.getInstance().getMongoHandler().getMatchCollection();
        matchCollection.countMatches(profile, modeFilter).subscribe(match -> {
            pages = (int) Math.ceil((double) match / (7 * 3));

            if (pages == 0) {
                endRequest(player);
            }
        });

        onPostChangePage(player, 1);
    }

    @Override
    public void onPostChangePage(Player player, int newPage) {
        if (matches.containsKey(newPage)) {
            return;
        }

        requesting = true;
        MatchCollection matchCollection = ClientAPI.getInstance().getMongoHandler().getMatchCollection();
        matchCollection.findMatches(profile, modeFilter, false, 7 * 3, (newPage - 1) * 7 * 3).buffer(7 * 3).subscribe(matchData -> {
            matches.put(newPage, Collections.unmodifiableList(matchData));
            endRequest(player);
        });
    }

    @Override
    public int getPages(Player player) {
        return pages <= 0 ? 1 : pages;
    }

    @Override
    public boolean onChangePage(Player player, int newPage) {
        return !requesting;
    }

    private void endRequest(Player player) {
        requesting = false;
        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "matchhistory_title");
    }

    @Override
    public boolean isAutoUpdate() {
        return false;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int page = getPage();
        if (!matches.containsKey(page)) {
            return buttons;
        }

        List<MatchData<?>> matches = this.matches.get(page);
        for (int i = 0; i < matches.size(); i++) {
            int slot = (page - 1) * 21 + i;

            MatchData<?> match = matches.get(i);
            MatchFilter matchFilter = MatchFilter.getByPredicate(match);
            buttons.put(slot, matchFilter.getButton(this, MatchMenu.this, profile, match));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (matches == null) {
            return buttons;
        }

        if (matches.isEmpty()) {
            buttons.put(22, new EmptyButton());
        } else {
            buttons.put(4, new FilterButton(modeFilter, modes));
        }

        return buttons;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "matchhistory_other_nogame", profile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "matchhistory_self_nogame"));
            }

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "matchhistory_title_nogame")).setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class FilterButton extends Button {
        private final Mode currentFilter;
        private final List<Mode> modes;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(CC.translateList(player, "matchhistory_filter_lore"));
            lore.add(" ");

            lore.add(" " + ((currentFilter == null ? "§2▪ §a" : "§8▪ §7")) + CC.translate(player, "matchhistory_filter_all"));
            for (Mode mode : modes) {
                boolean equals = currentFilter != null && currentFilter.getId().equals(mode.getId());

                lore.add(" " + ((equals ? "§2▪ §a" : "§8▪ §7")) + mode.getDisplayName());
            }
            lore.add(" ");
            lore.add(CC.translate(player, "matchhistory_filter_clickme"));

            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName(CC.translate(player, "matchhistory_filter_item_title")).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FilterMenu(profile, oldMenu, modes));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @RequiredArgsConstructor
        private static class FilterMenu extends SmallPaginatedMenu {
            private final Profile profile;
            private final Menu oldMenu;
            private final List<Mode> modes;

            @Override
            public String getPrePaginatedTitle(Player player) {
                return "Filtrer par mode";
            }

            @Override
            public Map<Integer, Button> getAllPagesButtons(Player player) {
                Map<Integer, Button> buttons = new HashMap<>();
                if (modes == null || modes.isEmpty()) {
                    return buttons;
                }

                for (int i = 0; i < modes.size(); i++) {
                    Mode mode = modes.get(i);
                    buttons.put(i, new ModeButton(mode));
                }

                return buttons;
            }

            @RequiredArgsConstructor
            private class ModeButton extends Button {
                private final Mode mode;

                @Override
                public ItemStack getItem(Player player) {
                    ItemBuilder builder = new ItemBuilder(ModeUtil.getDisplayItem(player, mode));
                    builder.setName("§6§l" + mode.getDisplayName());
                    builder.setLore(List.of("§7Permet de n'afficher que", "§7ce mode dans l'historique.", " ", CC.CLICK_ME));

                    return builder.toItemStack();
                }

                @Override
                public void clicked(Player player, ClickType clickType) {
                    BukkitAPI.getMenuHandler().openMenu(player, new MatchMenu(oldMenu, profile, mode));
                }
            }

            @Override
            public Menu getOldMenu() {
                return oldMenu;
            }
        }
    }

}
