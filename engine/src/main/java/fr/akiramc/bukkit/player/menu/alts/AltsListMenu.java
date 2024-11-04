package fr.akiramc.bukkit.player.menu.alts;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.Alt;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class AltsListMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;
    private final Profile profile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Comptes liés";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Alt alt : profile.getAlts().getAlts()) {
            buttons.put(buttons.size(), new AltButton(alt));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class AltButton extends Button {
        private final Alt alt;

        @Override
        public ItemStack getItem(Player player) {
            String name = API.getProfileHandler().getUsername(alt.getUniqueId());
            boolean banned = API.getPunishmentHandler().getActivePunishment(alt.getUniqueId(), PunishmentType.BAN) != null;

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setLore(
                    "§7Le joueur §c" + name + " §7est",
                    "§7lié à §b" + profile.getName() + "§7.",
                    " ",
                    " §8» §7Banni: " + (banned ? "§cOui" : "§aNon"),
                    " §8» §7Date: §b" + TimeUtil.formatDate(alt.getMatchedTime()),
                    " ",
                    "§6§l» §eTouche-drop: §cSupprimer"
            ).setName((banned ? "§c" : "§6") + "§l" + name).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile viewingProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!viewingProfile.getRanks().hasPermission(RankWeight.RESP)) {
                player.sendMessage(CC.prefix("§cTu n'as pas la permission.", CC.AKIRA_PREFIX));
                return;
            }

            if (clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Délier le compte", this.getItem(player),
                        AltsListMenu.this, target -> {
                    profile.getAlts().removeAlt(alt.getUniqueId());
                    API.getProfileHandler().saveProfile(profile);

                    API.getProfileHandler().loadProfile(alt.getUniqueId(), profile -> {
                        profile.getAlts().removeAlt(AltsListMenu.this.profile.getUniqueId());
                        API.getProfileHandler().saveProfile(profile);
                    });

                    BukkitAPI.getMenuHandler().openMenu(player, AltsListMenu.this);
                }));
            }
        }
    }
}
