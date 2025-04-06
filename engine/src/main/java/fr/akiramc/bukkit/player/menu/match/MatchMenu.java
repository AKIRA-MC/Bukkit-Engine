package fr.akiramc.bukkit.player.menu.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.InventoryUpdate;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.match.ProfileMatch;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.ToLongFunction;

@Getter
@Setter
public class MatchMenu extends PaginatedMenu {
    private final Profile profile;
    private final Menu oldMenu;

    private int filter = -1;
    private final Map<Integer, Mode> modes = new HashMap<>();

    private List<MatchData<?>> matches = null;

    public MatchMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getModeHandler().getModes().stream().filter(mode -> !mode.isInvisible() && mode.getStatistics().getMatchClass() != null)
                .sorted(Comparator.comparingInt(Mode::getPriority))
                .forEach(mode -> modes.put(modes.size(), mode));

        Collection<UUID> matchIds = profile.getMatch().getMatchIds();
        if (matchIds.isEmpty()) {
            matches = new ArrayList<>();
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
            return;
        }

        for (UUID matchId : matchIds) {
            API.getMatchHandler().loadMatch(matchId, match -> {
                if (match == null) {
                    matches = new ArrayList<>();
                    Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
                    return;
                }

                if (matches == null) {
                    matches = new ArrayList<>();
                }
                synchronized (matches) {
                    matches.add(match);
                }
                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
            });
        }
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
        ProfileMatch profileMatch = profile.getMatch();
        if (profileMatch.getMatchIds().isEmpty()) {
            return new HashMap<>();
        }

        if (matches == null) {
            return buttons;
        }

        synchronized (matches) {
            matches.sort(Comparator.comparingLong((ToLongFunction<MatchData>) MatchData::getTime).reversed());
        }

        if (filter == -1) {
            synchronized (matches) {
                for (MatchData<?> matchData : matches) {

                    MatchFilter matchFilter = MatchFilter.getByPredicate(matchData);
                    if (matchFilter == null) {
                        continue;
                    }

                    buttons.put(buttons.size(), matchFilter.getButton(this, MatchMenu.this, profile, matchData));
                }
            }
        } else {
            synchronized (matches) {
                Mode mode = modes.get(filter);
                for (MatchData<?> matchData : matches) {

                    if (!matchData.getModeId().equalsIgnoreCase(mode.getId())) {
                        continue;
                    }

                    MatchFilter matchFilter = MatchFilter.getByPredicate(matchData);
                    if (matchFilter == null) {
                        continue;
                    }

                    buttons.put(buttons.size(), matchFilter.getButton(this, MatchMenu.this, profile, matchData));
                }
            }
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
            buttons.put(4, new FilterButton(filter, modes));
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
        private final int currentFilter;
        private final Map<Integer, Mode> modes;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(CC.translateList(player, "matchhistory_filter_lore"));
            lore.add(" ");

            lore.add(" " + ((currentFilter == -1 ? "§2▪ §a" : "§8▪ §7")) + CC.translate(player, "matchhistory_filter_all"));
            for (Map.Entry<Integer, Mode> entry : modes.entrySet()) {
                boolean equals = entry.getKey() == currentFilter;
                                lore.add(" " + ((equals? "§2▪ §a" : "§8▪ §7")) +  entry.getValue().getDisplayName());
            }
            lore.add(" ");
            lore.add(CC.translate(player, "matchhistory_filter_clickme"));

            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName(CC.translate(player, "matchhistory_filter_item_title")).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            int newFilter = currentFilter == -1 ? 0 : currentFilter + 1;

            if (newFilter >= modes.size()) {
                newFilter = -1;
            }

            MatchMenu.this.setFilter(newFilter);
            MatchMenu.this.setPage(1);
            MatchMenu.this.getButtons().clear();

            BukkitAPI.getMenuHandler().openMenu(player, MatchMenu.this);
            InventoryUpdate.updateInventory(player, MatchMenu.this.getTitle(player));
            MatchMenu.this.onPostChangePage(player, MatchMenu.this.getPage());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

}
