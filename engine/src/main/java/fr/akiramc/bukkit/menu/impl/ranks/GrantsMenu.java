package fr.akiramc.bukkit.menu.impl.ranks;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class GrantsMenu extends SmallPaginatedMenu {

    private final String targetName;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Grades";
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

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null || profile.getRanks().getAllGrants().isEmpty()) {
            buttons.put(13, new EmptyButton());
        }

        return buttons;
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

        private final Profile profile;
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
                    " §8» §7Durée : §a" + TimeUtil.compactedDuration(grant.getDuration()),
                    " §8» §7Status : " + status,
                    " ",
                    "§8┃ §7Auteur :",
                    " §8» §7Pseudo : §b" + API.getProfileHandler().getUsername(grant.getIssuer()),
                    " §8» §7Raison : §b" + grant.getReason()));
            if (active && grant.getDuration() != -1) {
                lore.add(" ");
                lore.add("§8┃ §7Temps :");
                lore.add(" §8» §7Expiration : §e" + TimeUtil.formatDate(grant.getExpiration()));
                lore.add(" §8» §7Temps restant : §e" + TimeUtil.compactedDuration(timeRemaining));
            }
            lore.add(" ");
            lore.add("§6§l» §eTouche-drop : §cSupprimer");

            ChatColor color = (active ? (isInOneWeek ? ChatColor.GOLD : ChatColor.GREEN) : ChatColor.RED);
            return new ItemBuilder((active ? (isInOneWeek ? Heads.ORANGE_DYE : Heads.LIME_DYE) : Heads.RED_DYE).toItemStack())
                    .setName(color + "§l" + grant.getId().toString().substring(0, 8)).setLore(lore).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            
            if(clickType.equals(ClickType.DROP)){
                profile.getRanks().deleteGrant(grant);
                API.getProfileHandler().saveProfile(profile);
            }
        }
    }
}
