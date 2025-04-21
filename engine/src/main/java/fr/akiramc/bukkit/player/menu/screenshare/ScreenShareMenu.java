package fr.akiramc.bukkit.player.menu.screenshare;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.manage.ManagePlayerMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class ScreenShareMenu extends PaginatedMenu {
    @Override
    public String getPrePaginatedTitle(Player player) {
        return "ScreenShare";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<UUID> screenShares = API.getPunishmentHandler().getScreenShare();
        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(new HashSet<>(screenShares));

        for (UUID screenShare : screenShares) {
            buttons.put(buttons.size(), new ScreenShareButton(screenShare, usernames.get(screenShare)));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ScreenShareButton extends Button {
        private final UUID uniqueId;
        private final String playerName;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(playerName);

            boolean connected = API.getServerHandler().isPlayerOnline(uniqueId);
            builder.setName((connected ? "§a" : "§c") + playerName);

            List<String> lore = new ArrayList<>(List.of(
                    "§7Cliquez pour voir les informations",
                    "§7de ce joueur.",
                    "",
                    CC.CLICK_ME
            ));

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().loadProfile(uniqueId);
            if (profile == null) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "unexistant_player", playerName));
                return;
            }

            Guild guild = profile.getGuild();
            if (guild == null && profile.getGuildId() != null) {
                guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ManagePlayerMenu(BukkitEngine.getInstance(), profile, guild, ScreenShareMenu.this));
        }
    }
}
