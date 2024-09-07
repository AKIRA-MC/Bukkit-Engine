package fr.akiramc.bukkit.player.menu.history;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.history.data.ClientHistoryData;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.history.ProfileHistory;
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
public class HistoryMenu extends PaginatedMenu {
    private final Profile profile;
    private final Menu oldMenu;
    private HistoryFilter historyFilter = HistoryFilter.ALL;
    private List<HistoryData> histories = null;

    private final Object historyLock = new Object();

    public HistoryMenu(Menu oldMenu, Profile profile) {
        this.oldMenu = oldMenu;
        this.profile = profile;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        Collection<UUID> historyIds = profile.getHistory().getHistoryIds();
        if (historyIds.isEmpty()) {
            histories = new ArrayList<>();
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
            return;
        }

        for (UUID historyId : historyIds) {
            API.getHistoryHandler().loadHistory(historyId, history -> {
                if (history == null) {
                    histories = new ArrayList<>();
                    Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
                    return;
                }

                if (histories == null) {
                    histories = new ArrayList<>();
                }
                synchronized (historyLock) {
                    histories.add(history);
                }
                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
            });
        }
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Historique des Parties";
    }

    @Override
    public boolean isAutoUpdate() {
        return false;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        ProfileHistory profileHistory = profile.getHistory();
        if (profileHistory.getHistoryIds().isEmpty()) {
            return new HashMap<>();
        }

        if (histories == null) {
            return buttons;
        }

        histories.sort(Comparator.comparingLong((ToLongFunction<HistoryData>) HistoryData::getTime).reversed());

        if (historyFilter == HistoryFilter.ALL) {
            synchronized (historyLock) {
                for (HistoryData historyData : histories) {
                    for (HistoryFilter historyFilter : HistoryFilter.values()) {

                        if (historyFilter == HistoryFilter.ALL) {
                            continue;
                        }

                        if (historyFilter.getPredicate().test(historyData)) {
                            buttons.put(buttons.size(), historyFilter.getButton(this, HistoryMenu.this, profile, (ClientHistoryData<?>) historyData));
                        }
                    }
                }
            }

            return buttons;
        }

        synchronized (historyLock) {
            for (HistoryData historyData : histories) {
                if (historyFilter.getPredicate().test(historyData)) {
                    buttons.put(buttons.size(), historyFilter.getButton(this, HistoryMenu.this, profile, (ClientHistoryData<?>) historyData));
                }
            }
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (histories == null) {
            return buttons;
        }

        if (histories.isEmpty()) {
            buttons.put(22, new EmptyButton());
        } else {
            buttons.put(4, new FilterButton(historyFilter));
        }

        return buttons;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.add("§7Le joueur §b" + profile.getName() + "§7 n'a");
                lore.add("§7joué aucune partie.");
            } else {
                lore.add("§7Vous n'avez joué aucune");
                lore.add("§7partie.");
            }

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucune Partie").setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class FilterButton extends Button {

        private final HistoryFilter historyFilter;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet de changer le paramètre",
                    "§7d'affichage des parties.",
                    " "
            ));

            for (HistoryFilter value : HistoryFilter.values()) {
                lore.add(" §8» " + ((historyFilter == value ? "§a" : "§7")) + value.getName());
            }
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour changer");

            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§6§lParamètre").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            HistoryMenu.this.setHistoryFilter(historyFilter.next());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

}
