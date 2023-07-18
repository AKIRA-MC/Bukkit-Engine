package fr.rhodless.bukkit.menu.impl.ignore;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.impl.ProfileMenu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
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

public class IgnoreListMenu extends ReducedPaginatedMenu {
    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Joueurs ignorés";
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

        for (String ignoredPlayer : profile.getBlocks().getIgnoredPlayers()) {
            buttons.put(buttons.size(), new IgnoreButton(ignoredPlayer, profile));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        buttons.put(2, new ProfileMenu.ProfileButton(profile, false));
        buttons.put(3, new ProfileMenu.FriendsButton(profile, false));
        buttons.put(4, new ProfileMenu.GuildButton(profile, false));
        buttons.put(5, new ProfileMenu.BlockedPlayersButton(profile, true));
        buttons.put(6, new DisplayButton(new ItemBuilder(Heads.SOON.toItemStack()).setName("§8§lProchainement").setLore(
                "§fCette fonctionnalité n'est toujours pas",
                "§fdisponible, mais elle le sera bientôt."
        ).toItemStack()));

        if (profile.getBlocks().getIgnoredPlayers().isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Joueur").setLore(
                    "§cIl semblerait qu'il n'y ai aucun",
                    "§cjoueur à afficher"
            ).toItemStack();
        }
    }

    private static class IgnoreButton extends Button {
        private final String ignoredPlayer;
        private final Profile profile;

        public IgnoreButton(String ignoredPlayer, Profile profile) {
            this.ignoredPlayer = ignoredPlayer;
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(ignoredPlayer)
                    .setName("§e§l" + ignoredPlayer).setLore(
                            "§fVous ne recevrez ni §amessage§f, ni demande",
                            "§damis§f de la part de ce joueur.",
                            " ",
                            "§6§l» §eCliquez-ici pour débloquer ce joueur"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getBlocks().removeIgnored(ignoredPlayer);
            API.getProfileHandler().saveProfile(profile);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
