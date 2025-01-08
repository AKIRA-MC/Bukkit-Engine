package fr.akiramc.bukkit.server.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.server.menu.host.HostCreationMenu;
import fr.akiramc.bukkit.server.menu.host.ModeServersMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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

    private static final int[] MODE_SLOTS = new int[]{13, 21, 22, 14, 23};

    @Override
    public String getTitle(Player player) {
        return "Navigation";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new PracticeButton());

        int i = 0;
        for (Mode mode : API.getModeHandler().getModes().stream()
                .sorted(Comparator.comparing(Mode::getPriority)).toList()) {
            if (!mode.isInvisible()) {
                buttons.put(MODE_SLOTS[i], new ModeButton(mode));
                i++;
            }
        }

        for (int j = i; j < MODE_SLOTS.length; j++) {
            buttons.put(MODE_SLOTS[j], new SoonButton());
        }

        buttons.put(18, new HostCreationButton());

        ServerSelectorOverrider overrider = bukkitEngine.getServerSelectorOverrider();

        Button teleportToSpawnButton = overrider == null ? null : overrider.getTeleportToSpawnButton();
        if (teleportToSpawnButton != null) {
            buttons.put(39, teleportToSpawnButton);
        }

        Button parkourButton = overrider == null ? null : overrider.getParkourButton();
        if (parkourButton != null) {
            buttons.put(41, parkourButton);
        }

        buttons.put(40, new GameServersButton());

        return buttons;
    }

    public static class SoonButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.SOON.createItemStack(player)).setName("§8§lProchainement").setLore(
                    "§7Cette fonctionnalité n'est",
                    "§7pas encore disponible."
            ).toItemStack();
        }
    }

    private static class PracticeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int serversSize = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof PracticeServerData)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Material.BOW).setName("§c§lPractice").setLore(
                    "§7Permet de s'entraîner contre",
                    "§7d'autres §ejoueurs§7 dans des",
                    "§7combats §bPvP§7.",
                    " ",
                    "§8┃ §8Practice: §fSaison 1",
                    " §8» §7Kit Légendes (Rôles)",
                    " §8» §7Des dizaines de kits",
                    " §8» §7Des parties classés",
                    " §8» §7et bien plus...",
                    " ",
                    "§7Développé par §cRhodless",
                    " ",
                    " §8» §a" + serversSize + " §7joueurs en jeu",
                    " ",
                    "§6§l» §eClique pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ServerData serverData = API.getServerHandler().getServer(Bukkit.getPort());
            if (serverData instanceof PracticeServerData) {
                player.sendMessage(CC.prefix("§cTu es déjà connecté sur ce serveur", CC.AKIRA_PREFIX));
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
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.SPECIAL_CHEST.createItemStack(player)).setName("§9§lServeurs Publics").setLore(
                    "§7Permet de voir tous les",
                    "§7serveurs organisés par la",
                    "§7communauté.",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    "§6§l» §eClique pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModeServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    uhcServerData -> true, "Serveurs Publics"));
        }
    }

    private class HostCreationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.COMMAND_MINECART).setName("§6§lCréer un Serveur").setLore(
                    "§8[§c?§8] §8Demande un grade §3Kyoto",
                    " ",
                    "§7Permet de créer un serveur §ahost",
                    "§7que vous tu peux §bpersonnaliser",
                    "§7de A à Z.",
                    " ",
                    CC.CLICK_ME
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
                player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §6§LImpossible de créer une partie.");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu ne peux pas créer une partie.");
                player.sendMessage("  §7■ §6Raison: §eTu dois posséder un grade.");
                player.sendMessage();
                player.sendMessage(" §f[§e⭐§f] §eAchète un grade sur notre boutique");
                player.sendMessage("     §epour créer une partie personnalisée.");
                player.sendMessage(" §f[§6☰§f] §6https://store.akiramc.fr");
                player.sendMessage();
                player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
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
            return new ItemBuilder(getDisplayItem(player)).setName("§6§l" + mode.getDisplayName() + (mode.isOnlyPrivate() ? " §8(§cPrivé§8)" : ""))
                    .setLore(CC.translateList(player, translateKey, mode.getName(), String.valueOf(playerCount), mode.getVersion()))
                    .addLoreLine(" ").addLoreLine(CC.translate(player, "click_me"))
                    .toItemStack();
        }

        private ItemStack getDisplayItem(Player player) {
            String displayItem = mode.getDisplayItem();

            Heads head = Heads.fromName(displayItem);
            if (head != null) {
                return head.createItemStack(player);
            }

            Material material = Material.matchMaterial(displayItem);
            return new ItemStack(Objects.requireNonNullElse(material, Material.BARRIER));

        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (mode.isQueue() && mode instanceof MiniGameMode miniGameMode) {
                if (clickType.equals(ClickType.LEFT)) {
                    API.getQueueHandler().addPlayerGameQueue(player.getUniqueId(), miniGameMode);
                    return;
                }
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ModeServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    modeServerData -> {
                        if (mode.getId().equals("classic") && modeServerData instanceof UHCServerData) {
                            return true;
                        }
                        return modeServerData.getGameMode().equals(mode);
                    }, mode.getName()));
        }
    }
}
