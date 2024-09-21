package fr.akiramc.bukkit.player.menu.match.menu.impl.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.bukkit.player.menu.match.menu.AbstractMatchMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.MatchProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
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

public class MatchUHCMenu<T extends MatchUHC> extends AbstractMatchMenu<T> {
    private final Map<UUID, String> usernames = new HashMap<>();

    public MatchUHCMenu(Menu oldMenu, Profile profile, MatchData<T> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }

        alreadyRequested = true;

        Collection<MatchUHCProfile> profiles = matchData.getMatch().getProfiles();
        Set<UUID> uuids = profiles.stream().map(MatchProfile::getUniqueId).collect(Collectors.toSet());
        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);

        this.usernames.putAll(usernames);
        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Matches - " + getMatchData().getId();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Collection<MatchUHCProfile> profiles = matchData.getMatch().getProfiles();
        for (MatchUHCProfile uhcProfile : profiles) {
            buttons.put(buttons.size(), new GameProfileButton(uhcProfile, usernames.get(uhcProfile.getUniqueId())));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new MatchUHCButton<>(this, this, profile, matchData, matchFilter));
    }

    @RequiredArgsConstructor
    private class GameProfileButton extends Button {
        private final MatchUHCProfile uhcProfile;
        private final String username;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(username);
            builder.setName("§6§l" + (username == null ? "§c§lChargement..." : username));

            // todo redo
            builder.setLore(new ArrayList<>());
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchUHCInfoMenu(MatchUHCMenu.this, usernames, (MatchData<MatchUHC>) matchData, uhcProfile));
        }
    }
}
