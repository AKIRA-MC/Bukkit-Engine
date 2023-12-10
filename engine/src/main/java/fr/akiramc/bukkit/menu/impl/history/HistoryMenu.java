package fr.akiramc.bukkit.menu.impl.history;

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
    private HistoryFilter historyFilter = HistoryFilter.ALL;
    private final Menu oldMenu;

    private List<HistoryData> histories = null;

    public HistoryMenu(Profile profile, Menu oldMenu) {
        this.profile = profile;
        this.oldMenu = oldMenu;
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
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.autoUpdate(player));
            return;
        }

        for (UUID historyId : historyIds) {
            API.getHistoryHandler().loadHistory(historyId, history -> {
                if (history == null) {
                    histories = new ArrayList<>();
                    Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.autoUpdate(player));
                    return;
                }

                if (histories == null) {
                    histories = new ArrayList<>();
                }

                histories.add(history);
                Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.autoUpdate(player));
            });
        }
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Historique des Parties";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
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
            for (HistoryData historyData : histories) {
                for (HistoryFilter historyFilter : HistoryFilter.values()) {

                    if (historyFilter == HistoryFilter.ALL) {
                        continue;
                    }

                    if (historyFilter.getPredicate().test(historyData)) {
                        buttons.put(buttons.size(), historyFilter.getButton(this, profile, (ClientHistoryData<?>) historyData));
                    }
                }
            }
            return buttons;
        }

        for (HistoryData historyData : histories) {
            if (historyFilter.getPredicate().test(historyData)) {
                buttons.put(buttons.size(), historyFilter.getButton(this, profile, (ClientHistoryData<?>) historyData));
            }
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 4;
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

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Partie").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§cpartie à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class FilterButton extends Button {

        private final HistoryFilter historyFilter;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§fPermet de §achanger §fle filtrage du",
                    "§fmenu §edes historiques§f.",
                    " "
            ));

            for (HistoryFilter value : HistoryFilter.values()) {
                lore.add(" §8» " + ((historyFilter == value ? "§a" : "§7")) + value.getName());
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour changer");

            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§a§lFiltrage").setLore(lore).toItemStack();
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
