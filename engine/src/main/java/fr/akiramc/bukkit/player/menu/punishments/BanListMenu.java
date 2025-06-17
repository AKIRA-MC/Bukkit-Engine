package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.mongo.collections.PunishmentsCollection;
import fr.akiramc.shared.punishment.ClientPunishment;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class BanListMenu extends PaginatedMenu {
    private final BukkitEngine bukkitEngine;

    private boolean requesting = false;
    private final Map<Integer, List<ClientPunishment>> loadedPunishments = new HashMap<>();

    private int pages = -1;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "banlist_title");
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public boolean isAutoUpdate() {
        return false;
    }

    @Override
    public void onOpen(Player player) {
        if (alreadyRequested) {
            return;
        }

        alreadyRequested = true;
        PunishmentsCollection punishmentsCollection = bukkitEngine.getClientAPI().getMongoHandler().getPunishmentsCollection();
        punishmentsCollection.countValidPunishments().subscribe(matches -> {
            pages = (int) Math.ceil((double) matches / (7 * 3));

            if (pages == 0) {
                endRequest(player);
            }
        });

        onPostChangePage(player, 1);
    }

    @Override
    public int getPages(Player player) {
        return pages <= 0 ? 1 : pages;
    }

    @Override
    public void onPostChangePage(Player player, int newPage) {
        if (loadedPunishments.containsKey(newPage)) {
            return;
        }

        requesting = true;
        PunishmentsCollection punishmentsCollection = bukkitEngine.getClientAPI().getMongoHandler().getPunishmentsCollection();
        punishmentsCollection.findValidPunishments(7 * 3, (newPage - 1) * (7 * 3)).buffer(7 * 3).subscribe(engineMatches -> {
            loadedPunishments.put(newPage, new ArrayList<>(engineMatches));
            endRequest(player);
        });
    }

    private void endRequest(Player player) {
        requesting = false;
        Bukkit.getScheduler().runTask(bukkitEngine, () -> this.manualUpdate(player));
    }

    @Override
    public boolean onChangePage(Player player, int newPage) {
        return !requesting;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int page = getPage();
        if (!loadedPunishments.containsKey(page)) {
            return buttons;
        }

        List<ClientPunishment> matches = loadedPunishments.get(page);
        for (int i = 0; i < matches.size(); i++) {
            int slot = (page - 1) * 21 + i;
            buttons.put(slot, new PunishmentButton(matches.get(i)));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class PunishmentButton extends Button {
        private final ClientPunishment clientPunishment;

        @Override
        public ItemStack getItem(Player player) {
            return PunishmentListMenu.getPunishmentItem(clientPunishment, false, true, player, true);
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new ViewPunishmentModificationsMenu(BanListMenu.this, clientPunishment, true));
        }
    }
}
