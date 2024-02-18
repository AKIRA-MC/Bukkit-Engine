package fr.akiramc.bukkit.menu.impl.blacklist;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.blacklist.ProfileBlacklist;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class BlacklistMenu extends PaginatedMenu {
    private final Guild guild;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Liste noire";
    }

    @Override
    public int getGlassColor() {
        return 1;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return buttons;
        }

        for (ProfileBlacklist profileBlacklist : profile.getBlacklists().getBlacklistedPlayers()) {
            buttons.put(buttons.size(), new BlackListButton(profileBlacklist, profile));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        if (profile.getBlacklists().getBlacklistedPlayers().isEmpty()) {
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

    private static class BlackListButton extends Button {
        private final ProfileBlacklist profileBlacklist;
        private final Profile profile;

        public BlackListButton(ProfileBlacklist profileBlacklist, Profile profile) {
            this.profileBlacklist = profileBlacklist;
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {

            String username = API.getProfileHandler().getUsername(profileBlacklist.getUniqueId());

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(username)
                    .setName("§6§l" + username).setLore(
                            " ",
                            "§8┃ §7Informations:",
                            " §8» §7Joueur: §e" + username,
                            " §8» §7Date: §e" + TimeUtil.formatDate(profileBlacklist.getExecutedAt()),
                            " §8» §7Raison: §e" + profileBlacklist.getReason(),
                            " "
                    ).toItemStack();
        }
    }
}
