package fr.akiramc.bukkit.player.menu.history.menu.impl.allstars;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.history.button.impl.HistoryAllStarsButton;
import fr.akiramc.bukkit.player.menu.history.menu.AbstractHistoryMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.defaults.HistoryAllStars;
import fr.akiramc.shared.history.profile.HistoryProfile;
import fr.akiramc.shared.history.profile.defaults.HistoryAllStarsProfile;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class HistoryAllStarsMenu extends AbstractHistoryMenu<HistoryData<HistoryAllStars>> {
    private final Map<UUID, String> usernames = new HashMap<>();

    public HistoryAllStarsMenu(Menu oldMenu, Profile profile, HistoryData<HistoryAllStars> historyData) {
        super(oldMenu, profile, historyData);
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }

        alreadyRequested = true;

        Set<UUID> uuids = getHistoryData().getHistory().getProfiles().stream().map(HistoryProfile::getUniqueId).collect(Collectors.toSet());
        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);

        this.usernames.putAll(usernames);
        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Historique - " + getHistoryData().getId().toString().substring(0, 8);
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (HistoryAllStarsProfile allStarsProfile : getHistoryData().getHistory().getProfiles()) {
            buttons.put(buttons.size(), new GameProfileButton(allStarsProfile, usernames.get(allStarsProfile.getUniqueId())));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new HistoryAllStarsButton(this, this, profile, historyData));
    }

    @RequiredArgsConstructor
    private class GameProfileButton extends Button {
        private final HistoryAllStarsProfile allStarsProfile;
        private final String username;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(username);
            builder.setName("§6§l" + (username == null ? "§c§lChargement..." : username));

            List<String> lore = List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Rôle: §a" + allStarsProfile.getRoleName(),
                    " §8» §7Camp: §a" + allStarsProfile.getCampName(),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new HistoryAllStarsInfoMenu(HistoryAllStarsMenu.this, usernames, getHistoryData(),
                    allStarsProfile));
        }
    }
}
