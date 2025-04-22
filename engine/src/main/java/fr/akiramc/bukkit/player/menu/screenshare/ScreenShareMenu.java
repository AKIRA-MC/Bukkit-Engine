package fr.akiramc.bukkit.player.menu.screenshare;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.manage.ManagePlayerMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.screenshare.ScreenShare;
import fr.akiramc.shared.screenshare.ScreenShareHandler;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class ScreenShareMenu extends PaginatedMenu {
    @Override
    public String getPrePaginatedTitle(Player player) {
        return "ScreenShare";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
        Collection<ScreenShare> screenShares = screenShareHandler.getScreenShares()
                .stream().sorted(new ScreenShareComparator()).toList();

        boolean toggle = false;

        Set<UUID> uuids = new HashSet<>();
        for (ScreenShare screenShare : screenShares) {
            uuids.add(screenShare.getPlayer());
            uuids.add(screenShare.getFrom());
        }

        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);
        for (ScreenShare screenShare : screenShares) {
            String playerName = usernames.get(screenShare.getPlayer());
            String fromName = usernames.get(screenShare.getFrom());
            boolean connected = API.getServerHandler().isPlayerOnline(screenShare.getPlayer());

            if (!connected && !toggle) {
                toggle = true;
                buttons.put(buttons.size(), new GlassButton(14));
            }

            buttons.put(buttons.size(), new ScreenShareButton(screenShare, connected, playerName, fromName));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ScreenShareButton extends Button {
        private final ScreenShare screenShare;
        private final boolean connected;
        private final String playerName;
        private final String fromName;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(playerName);

            ChatColor color = connected ? ChatColor.GREEN : ChatColor.RED;

            builder.setName(color + playerName);

            List<String> lore = new ArrayList<>(List.of(
                    "§7Cliquez pour voir les informations",
                    "§7de ce joueur.",
                    "",
                    color + "▪ §fAjouté: " + color + fromName,
                    color + "▪ §fDate: " + color + TimeUtil.formatDate(screenShare.getAddedAt()),
                    "",
                    CC.CLICK_ME
            ));

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().loadProfile(screenShare.getPlayer());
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
