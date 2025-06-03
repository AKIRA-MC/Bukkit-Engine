package fr.akiramc.bukkit.player.menu.ranks;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class GrantsMenu extends SmallPaginatedMenu {

    private final String targetName;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "grants_menu_title");
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public boolean isUpdateAfterClick() {
        return true;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().loadProfile(targetName);
        if (profile == null) {
            return buttons;
        }

        for (ProfileGrant grant : profile.getRanks().getAllGrants()) {
            buttons.put(buttons.size(), new GrantButton(profile, grant));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().loadProfile(targetName);
        if (profile == null || profile.getRanks().getAllGrants().isEmpty()) {
            buttons.put(13, new EmptyButton());
        }

        return buttons;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(CC.translateList(player, "grants_menu_empty_lore", targetName));

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "grants_menu_empty")).setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class GrantButton extends Button {

        private final Profile profile;
        private final ProfileGrant grant;

        @Override
        public ItemStack getItem(Player player) {
            boolean active = grant.isActive();
            long expiration = grant.getExpiration();
            boolean isInOneWeek = expiration > 0 && expiration - System.currentTimeMillis() < 604800000L;
            long timeRemaining = grant.getExpiration() - System.currentTimeMillis();

            String status = (active ? CC.translate(player, "grants_menu_active") : CC.translate(player, "grants_menu_expired"));
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "grants_menu_lore", grant.getRank().getName(), TimeUtil.formatDate(grant.getExecutedAt()),
                    TimeUtil.compactedDuration(grant.getDuration()), status, API.getProfileHandler().getUsername(grant.getIssuer()), grant.getReason()));

            if (active && grant.getDuration() != -1) {
                lore.add(" ");
                lore.addAll(CC.translateList(player, "grants_menu_lore_expiration", TimeUtil.formatDate(grant.getExpiration()),
                        TimeUtil.compactedDuration(timeRemaining)));
            }
            lore.add(" ");
            lore.add(CC.translate(player, "grants_menu_delete"));

            return new ItemBuilder((active ? (isInOneWeek ? Heads.ORANGE_DYE : Heads.LIME_DYE) : Heads.RED_DYE).createItemStack(player))
                    .setName(CC.translate(player, "grants_menu_item_title", grant.getId().toString().substring(0, 6))).setLore(lore).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (apiProfile == null || !apiProfile.getRanks().hasPermission(RankWeight.RESP)) {
                player.sendMessage(CC.error("Vous n'avez pas la permission de supprimer ce grade."));
                return;
            }

            if (clickType.equals(ClickType.DROP) && apiProfile.getRanks().hasPermission(grant.getRank().getWeight())) {
                profile.getRanks().deleteGrant(grant);
                API.getProfileHandler().saveProfile(profile);
            }
        }
    }
}
