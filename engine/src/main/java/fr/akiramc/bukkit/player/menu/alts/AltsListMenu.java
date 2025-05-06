package fr.akiramc.bukkit.player.menu.alts;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.Alt;
import fr.akiramc.shared.profile.modules.alts.protocol.packet.ProfileAltRemovePacket;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class AltsListMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;
    private final Profile profile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "grid_accounts_menu_title");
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

            List<String> lore = CC.translateList(player, "grid_accounts_menu_lore", name, profile.getName(),
                    banned ? "§c" + CC.translate(player, "yes") : "§a" + CC.translate(player, "no"), TimeUtil.formatDate(alt.getMatchedTime()));
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setLore(lore)
                    .setName((banned ? "§c" : "§6") + "§l" + name).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile viewingProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!viewingProfile.getRanks().hasPermission(RankWeight.RESP)) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                return;
            }

            if (clickType == ClickType.LEFT) {
                API.getProfileHandler().loadProfile(alt.getUniqueId(), profile -> {
                    if (profile == null) {
                        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unexistant_player", API.getProfileHandler().getUsername(alt.getUniqueId())));
                        return;
                    }

                    Guild guild = profile.getGuild();
                    if (guild == null && profile.getGuildId() != null) {
                        guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
                    }

                    BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(BukkitEngine.getInstance(), profile, guild, AltsListMenu.this));
                });
                return;
            }

            if (clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "grid_accounts_menu_remove_grid"), this.getItem(player),
                        AltsListMenu.this, target -> {
                    profile.getAlts().removeAlt(alt.getUniqueId());
                    API.getProfileHandler().saveProfile(profile);

                    API.getProfileHandler().loadProfile(alt.getUniqueId(), profile -> {
                        profile.getAlts().removeAlt(AltsListMenu.this.profile.getUniqueId());
                        API.getProfileHandler().saveProfile(profile);
                    });

                    API.getProtocolHandler().sendPacket(new ProfileAltRemovePacket(profile.getUniqueId(), alt.getUniqueId()));

                    BukkitAPI.getMenuHandler().openMenu(player, AltsListMenu.this);
                }));
            }
        }
    }
}
