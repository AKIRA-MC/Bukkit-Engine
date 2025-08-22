package fr.akiramc.bukkit.server.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.shop.ShopMenu;
import fr.akiramc.bukkit.player.menu.shop.ShopMenuType;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.server.menu.host.HostCreationMenu;
import fr.akiramc.bukkit.server.menu.host.ModeServersMenu;
import fr.akiramc.bukkit.util.ModeUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RequiredArgsConstructor
public class ServerSelectorMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    private static final int[] MODE_SLOTS = new int[]{14, 22, 23, 15, 24};

    @Override
    public String getTitle(Player player) {
        return CC.translate(player, "navigation_title");
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean legacy = BukkitAPI.isLegacyVersion(player);
        if (legacy) {
            for (int i : new int[]{2, 3, 4, 5, 6, 10, 16, 20, 21, 22, 23, 24}) {
                buttons.put(i, new GlassButton(15));
            }
            buttons.put(12, new GlassButton(7));
            buttons.put(14, new GlassButton(7));

            buttons.put(11, new PracticeButton());

            buttons.put(13, new LegacyClassicUHCButton());

            Mode allStarsMode = API.getModeHandler().getMode("allstars");
            buttons.put(15, new ModeButton(allStarsMode));

            return buttons;
        }

        buttons.put(13, new PracticeButton());

        for (int i : new int[]{2, 3, 5, 6, 10, 16, 28, 34, 38, 42}) {
            buttons.put(i, new GlassButton(15));
        }

        int i = 0;
        for (Mode mode : API.getModeHandler().getModes().stream()
                .sorted(Comparator.comparing(Mode::getPriority)).toList()) {

            if (i >= MODE_SLOTS.length) {
                break;
            }

            if (!mode.isInvisible()) {
                buttons.put(MODE_SLOTS[i], new ModeButton(mode));
                i++;
            }
        }

        for (int j = i; j < MODE_SLOTS.length; j++) {
            buttons.put(MODE_SLOTS[j], new SoonButton());
        }

        buttons.put(20, new HostCreationButton());

        ServerSelectorOverrider overrider = bukkitEngine.getServerSelectorOverrider();

        Button teleportToSpawnButton = overrider == null ? null : overrider.getTeleportToSpawnButton();
        if (teleportToSpawnButton != null) {
            buttons.put(39, teleportToSpawnButton);
        }

        Button parkourButton = overrider == null ? null : overrider.getParkourButton();
        if (parkourButton != null) {
            //buttons.put(41, parkourButton);
        }

        buttons.put(11, new ProfileButton());
        buttons.put(40, new StoreButton());
        buttons.put(41, new GameServersButton());

        return buttons;
    }

    public static class SoonButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.SOON.createItemStack(player)).setName(CC.translate(player, "soon_button_name")).setLore(
                    CC.translate(player, "soon_button_lore_1"),
                    CC.translate(player, "soon_button_lore_2")
            ).toItemStack();
        }
    }

    private class PracticeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int onlinePlayers = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof PracticeServerData)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Material.DIAMOND_SWORD).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().setName(CC.translate(player, "practice_button_name")).setLore(
                    CC.translate(player, "practice_button_lore_0"),
                    " ",
                    CC.translate(player, "practice_button_lore_1"),
                    CC.translate(player, "practice_button_lore_2"),
                    CC.translate(player, "practice_button_lore_3"),
                    CC.translate(player, "practice_button_lore_4"),
                    " ",
                    CC.translate(player, "practice_button_online_players", String.valueOf(onlinePlayers)),
                    " ",
                    CC.translate(player, "click_to_access")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
            if (serverData instanceof PracticeServerData) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "already_connected_server"));
                return;
            }

            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
            Punishment punishment = bukkitPlayer.getPunishment(BukkitServerType.PRACTICE, PunishmentType.BAN);
            if(punishment != null) {
                player.sendMessage(bukkitEngine.getStaffHandler().getBanComponent(player.getUniqueId(), punishment));
                return;
            }

            player.closeInventory();
            API.getServerHandler().sendPlayer(player.getUniqueId(), "Practice-1");
        }
    }

    private class GameServersButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof ModeServerData modeServerData && !modeServerData.isPrivateServer())
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.CHEST_MINECART.createItemStack(player)).setName(CC.translate(player, "public_servers_button_name")).setLore(
                    CC.translate(player, "public_servers_button_lore_1"),
                    CC.translate(player, "public_servers_button_lore_2"),
                    CC.translate(player, "public_servers_button_lore_3"),
                    " ",
                    CC.translate(player, "public_servers_player_count", String.valueOf(playerCount)),
                    " ",
                    CC.translate(player, "click_to_access")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModeServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    _ -> true, CC.translate(player, "public_servers_title")));
        }
    }

    private class HostCreationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.COMMAND_BLOCK.createItemStack(player)).setName(CC.translate(player, "create_server_button_name")).setLore(
                    CC.translate(player, "create_server_button_lore_1"),
                    " ",
                    CC.translate(player, "create_server_button_lore_2"),
                    CC.translate(player, "create_server_button_lore_3"),
                    CC.translate(player, "create_server_button_lore_4"),
                    " ",
                    CC.translate(player, "click_me")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            boolean hasPermission = false;

            for (Mode mode : API.getModeHandler().getModes()) {
                if (mode.isHostable() && !mode.isInvisible() && profile.getRanks().hasPermission(mode.getWeight())) {
                    hasPermission = true;
                    break;
                }
            }

            if (!hasPermission) {
                player.sendMessage(CC.translate(player, "host_no_permission_border"));
                player.sendMessage();
                player.sendMessage(CC.translate(player, "host_no_permission_title"));
                player.sendMessage();
                player.sendMessage(CC.translate(player, "host_no_permission_info"));
                player.sendMessage(CC.translate(player, "host_no_permission_reason"));
                player.sendMessage();
                player.sendMessage(CC.translate(player, "host_no_permission_buy_1"));
                player.sendMessage(CC.translate(player, "host_no_permission_buy_2"));
                player.sendMessage(CC.translate(player, "host_no_permission_store_link"));
                player.sendMessage();
                player.sendMessage(CC.translate(player, "host_no_permission_border"));
                playFail(player);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new HostCreationMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class ModeButton extends Button {
        private final Mode mode;

        @Override
        public ItemStack getItem(Player player) {

            int playerCount;
            if (mode.getId().equals("classic")) {
                playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                        .filter(serverData -> serverData instanceof UHCServerData)
                        .mapToInt(ServerData::getOnlinePlayers)
                        .sum();
            } else {
                playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                        .filter(serverData -> serverData instanceof ModeServerData)
                        .map(serverData -> (ModeServerData) serverData)
                        .filter(modeServerData -> modeServerData.getGameMode().equals(mode))
                        .mapToInt(ServerData::getOnlinePlayers)
                        .sum();
            }

            String translateKey = "main_menu_mode_" + mode.getId().toLowerCase() + "_lore";
            boolean legacy = BukkitAPI.isLegacyVersion(player);
            return new ItemBuilder(ModeUtil.getDisplayItem(player, mode)).setName("§6§l" + mode.getDisplayName())
                    .setLore(CC.translateList(player, translateKey, mode.getName(), String.valueOf(playerCount), mode.getVersion()))
                    .addLoreLine(" ").addLoreLine(CC.translate(player, !legacy ? "click_me" : "click_me_disabled"))
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            boolean legacy = BukkitAPI.isLegacyVersion(player);
            if (legacy && mode instanceof UHCMode) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "legacy_mode_error"));
                return;
            }

            if (mode.isQueue() && mode instanceof MiniGameMode miniGameMode) {
                if (clickType.equals(ClickType.LEFT)) {
                    API.getQueueHandler().addPlayerGameQueue(player.getUniqueId(), miniGameMode);
                    return;
                }
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ModeServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    modeServerData -> {
                        return modeServerData.getGameMode().equals(mode) || (mode.getId().equals("classic") && modeServerData instanceof UHCServerData);
                    }, mode.getName()));
        }
    }

    private class StoreButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.GOLD_CHEST.createItemStack(player)).setName(CC.translate(player, "store_button_name")).setLore(
                    CC.translate(player, "store_button_lore_1"),
                    CC.translate(player, "store_button_lore_2"),
                    CC.translate(player, "store_button_lore_3"),
                    CC.translate(player, "store_button_lore_4"),
                    " ",
                    CC.translate(player, "click_to_access")
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ServerData currentServerData = bukkitEngine.getClientAPI().getServerHandler().getCurrentFirstServerData();
            ShopMenuType type = currentServerData instanceof PracticeServerData ? ShopMenuType.PRACTICE : ShopMenuType.UHC;

            BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, type, null));
        }
    }

    private class ProfileButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setName(CC.translate(player, "profile_button_name")).setLore(
                    CC.translate(player, "profile_button_lore_1"),
                    CC.translate(player, "profile_button_lore_2"),
                    CC.translate(player, "profile_button_lore_3"),
                    " ",
                    CC.translate(player, "click_to_access")
            ).setSkullOwner(player.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            BukkitAPI.getMenuHandler().openMenu(player, new ProfileMenu(bukkitEngine, profile, null, ServerSelectorMenu.this));
        }
    }

    private static class LegacyClassicUHCButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.UHC.createItemStack(player)).setName(CC.translate(player, "legacy_classic_uhc_button_name")).setLore(
                    CC.translate(player, "legacy_classic_uhc_button_lore_1"),
                    CC.translate(player, "legacy_classic_uhc_button_lore_2"),
                    CC.translate(player, "legacy_classic_uhc_button_lore_3"),
                    " ",
                    CC.translate(player, "click_me_disabled")
            ).toItemStack();
        }
    }
}
