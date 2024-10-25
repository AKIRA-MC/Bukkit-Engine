package fr.akiramc.bukkit.player.menu.match.button;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.AbstractMatchMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

@RequiredArgsConstructor
@Getter
public abstract class AbstractMatchButton<T extends Match> extends Button {
    protected final Menu oldMenu;
    protected final Menu menu;
    protected final Profile profile;
    protected final MatchData<T> matchData;
    protected final MatchFilter matchFilter;

    public boolean onPreClicked(Player player, ClickType clickType) {
        return false;
    }

    @Override
    public final void clicked(Player player, ClickType clickType) {
        boolean preClicked = onPreClicked(player, clickType);
        if (preClicked) {
            return;
        }

        if (matchFilter.getMenuClass() == null) {
            return;
        }

        if (menu instanceof AbstractMatchMenu<?>) {
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, matchFilter.getMenu(oldMenu, profile, matchData));
    }

    @Override
    public final void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
    }
}