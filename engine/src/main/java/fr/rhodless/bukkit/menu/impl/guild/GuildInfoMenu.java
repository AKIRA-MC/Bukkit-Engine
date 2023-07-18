package fr.rhodless.bukkit.menu.impl.guild;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.impl.ProfileMenu;
import fr.rhodless.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class GuildInfoMenu extends ReducedPaginatedMenu {
    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Guilde";
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return buttons;
        }

        // todo

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        buttons.put(2, new ProfileMenu.ProfileButton(profile, false));
        buttons.put(3, new ProfileMenu.FriendsButton(profile, false));
        buttons.put(4, new ProfileMenu.GuildButton(profile, true));
        buttons.put(5, new ProfileMenu.BlockedPlayersButton(profile, false));
        buttons.put(6, new DisplayButton(new ItemBuilder(Heads.SOON.toItemStack()).setName("§8§lProchainement").setLore(
                "§fCette fonctionnalité n'est toujours pas",
                "§fdisponible, mais elle le sera bientôt."
        ).toItemStack()));

        buttons.put(22, new EmptyButton());

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Guilde").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§cguilde à afficher"
            ).toItemStack();
        }
    }
}
