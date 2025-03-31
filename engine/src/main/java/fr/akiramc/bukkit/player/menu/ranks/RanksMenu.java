package fr.akiramc.bukkit.player.menu.ranks;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class RanksMenu extends SmallPaginatedMenu {
    private final Profile profile;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "ranks_menu_title");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (profile == null || profile.getRanks().getAllGrants().isEmpty()) {
            buttons.put(2, new EmptyButton());
            return buttons;
        }

        for (ProfileGrant grant : profile.getRanks().getAllGrants()) {
            buttons.put(buttons.size(), new GrantButton(grant));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            if (viewing) {
                lore.addAll(CC.translateList(player, "ranks_menu_no_rank_lore_other", profile.getName()));
            } else {
                lore.addAll(CC.translateList(player, "ranks_menu_no_rank_lore_self"));
            }

            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "ranks_menu_no_rank")).setLore(lore).toItemStack();
        }
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    private class GrantButton extends Button {
        private final ProfileGrant grant;

        @Override
        public ItemStack getItem(Player player) {
            boolean active = grant.isActive();
            long expiration = grant.getExpiration();
            boolean isInOneWeek = expiration > 0 && expiration - System.currentTimeMillis() < 604800000L;
            long timeRemaining = grant.getExpiration() - System.currentTimeMillis();

            String status = (active ? CC.translate(player, "active") : CC.translate(player, "expired"));
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "ranks_menu_grant_lore", grant.getRank().getName(), TimeUtil.formatDate(grant.getExecutedAt()),
                    TimeUtil.compactedDuration(grant.getDuration()), status, API.getProfileHandler().getUsername(grant.getIssuer()), grant.getReason()));

            if (active && grant.getDuration() != -1) {
                lore.add(" ");
                lore.addAll(CC.translateList(player, "ranks_menu_grant_duration", TimeUtil.formatDate(grant.getExpiration()), TimeUtil.compactedDuration(timeRemaining)));
            }
            lore.add(" ");

            return new ItemBuilder((active ? (isInOneWeek ? Heads.ORANGE_DYE : Heads.LIME_DYE) : Heads.RED_DYE).createItemStack(player))
                    .setName(CC.translate(player, "ranks_menu_grant_title", grant.getId().toString().substring(0, 6))).setLore(lore).toItemStack();
        }
    }
}
