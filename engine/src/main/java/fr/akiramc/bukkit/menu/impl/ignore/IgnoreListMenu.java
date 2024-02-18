package fr.akiramc.bukkit.menu.impl.ignore;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class IgnoreListMenu extends PaginatedMenu {
    private final Guild guild;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Joueurs ignorés";
    }

    @Override
    public int getGlassColor() {
        return 4;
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
        if (profile.getBlocks().getIgnoredPlayers().isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Joueur").setLore(
                    "§cIl semblerait qu'il n'y ait aucun",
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
                    .setName("§6§l" + ignoredPlayer).setLore(
                            "§7Vous ne recevrez ni §amessage§7",
                            "§7ni demande d'§aami§7 de la part",
                            "§7de §b" + ignoredPlayer + "§7.",
                            " ",
                            "§f§l» §eCliquez-ici pour débloquer ce joueur"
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
