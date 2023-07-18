package fr.rhodless.bukkit.menu.impl.ranks;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.profile.modules.rank.ProfileGrant;
import fr.rhodless.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class RanksMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Grades";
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

        for (ProfileGrant grant : profile.getRanks().getAllGrants()) {
            buttons.put(buttons.size(), new GrantButton(grant));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null || profile.getRanks().getAllGrants().isEmpty()) {
            buttons.put(13, new EmptyButton());
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Grade").setLore(
                    "§cIl semblerait qu'il n'y ai aucun",
                    "§cgrade à afficher"
            ).toItemStack();
        }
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

            String status = (active ? "§aActif" : "§cExpiré");
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Grade : " + grant.getRank().getName(),
                    " §8» §7Date : §a" + TimeUtil.formatDate(grant.getExecutedAt()),
                    " §8» §7Durée : §a" + TimeUtil.getReallyNiceTime3(grant.getDuration()),
                    " §8» §7Status : " + status,
                    " ",
                    "§8┃ §7Auteur :",
                    " §8» §7Pseudo : §b" + API.getProfileHandler().getUsername(grant.getIssuer()),
                    " §8» §7Raison : §b" + grant.getReason()));
            if (active && grant.getDuration() != -1) {
                lore.add(" ");
                lore.add("§8┃ §7Temps :");
                lore.add(" §8» §7Expiration : §e" + TimeUtil.formatDate(grant.getExpiration()));
                lore.add(" §8» §7Temps restant : §e" + TimeUtil.getReallyNiceTime3(timeRemaining));
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour rafraichir");

            ChatColor color = (active ? (isInOneWeek ? ChatColor.GOLD : ChatColor.GREEN) : ChatColor.RED);
            return new ItemBuilder((active ? (isInOneWeek ? Heads.ORANGE_DYE : Heads.LIME_DYE) : Heads.RED_DYE).toItemStack())
                    .setName(color + "§l" + grant.getId().toString().substring(0, 8)).setLore(lore).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
