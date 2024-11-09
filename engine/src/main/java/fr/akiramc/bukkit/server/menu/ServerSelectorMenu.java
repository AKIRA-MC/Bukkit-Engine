package fr.akiramc.bukkit.server.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.server.menu.host.HostCreationMenu;
import fr.akiramc.bukkit.server.menu.host.UHCServersMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCGameMode;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ServerSelectorMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    @Override
    public String getTitle(Player player) {
        return "Navigation";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new JJKButton());
        buttons.put(13, new PracticeButton());
        buttons.put(21, new AllStarsButton());
        buttons.put(22, new WanoButton());

        buttons.put(14, new SoonButton());
        buttons.put(23, new SoonButton());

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

            return new ItemBuilder(Heads.SPECIAL_CHEST.createItemStack(player)).setName("§6§lServeurs Publics").setLore(
                    "§7Permet de visualiser la liste",
                    "§7des serveurs publics.",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    "§6§l» §eClique pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new UHCServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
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
            if (!profile.getRanks().hasPermission(RankWeight.VIP + 1) && profile.getAsHosts() <= 0) {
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

    private class JJKButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .map(serverData -> (UHCServerData) serverData)
                    .filter(uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.JJK)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.GOJO.createItemStack(player)).setName("§6§lJujutsu Kaisen UHC").setLore(
                    "§7Permet de §bvisualiser§7 tous les",
                    "§eserveurs§7 liés à ce mode de jeu.",
                    " ",
                    "§8§m┃ §8§mNouvelle version: §7§m2.0",
                    " §8§m» §7§mRefonte des rôles",
                    " §8§m» §7§mNovelles particularités",
                    " §8§m» §7§mNouvelles mécaniques",
                    " §8§m» §7§met bien plus...",
                    " ",
                    " §8» §7Version §a1.5§7...",
                    " ",
                    "§7Développé par §cRhodless",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new UHCServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.JJK, "Jujutsu Kaisen UHC"));
        }
    }

    private class WanoButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .map(serverData -> (UHCServerData) serverData)
                    .filter(uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.WANO)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.LUFFY.createItemStack(player)).setName("§6§lWano").setLore(
                    "§7Permet de §bvisualiser§7 tous les",
                    "§eserveurs§7 liés à ce mode de jeu.",
                    " ",
                    "§8┃ §8Ouverture du mode: §fWano",
                    " §8» §731 rôles et 5 empereurs",
                    " §8» §7Map custom et inédite",
                    " §8» §7Team de 5 joueurs",
                    " ",
                    "§7Développé par §cKrimKujo",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new UHCServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.WANO, "Wano"));
        }
    }

    private class AllStarsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            int playerCount = API.getServerHandler().getServers(ServerType.BUKKIT).stream()
                    .filter(serverData -> serverData instanceof UHCServerData)
                    .map(serverData -> (UHCServerData) serverData)
                    .filter(uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.ALL_STARS)
                    .mapToInt(ServerData::getOnlinePlayers)
                    .sum();

            return new ItemBuilder(Heads.KILLUA.createItemStack(player)).setName("§6§lAllStars §8(§cPrivé§8)").setLore(
                    "§7Permet de §bvisualiser§7 tous les",
                    "§eserveurs§7 liés à ce mode de jeu.",
                    " ",
                    "§8┃ §8Mode de Jeu privé: §fAllStars",
                    " §8» §7Des rôles d'univers différents",
                    " §8» §7Des mécaniques inédites",
                    " ",
                    "§7Développé par §cRhodless",
                    " ",
                    " §8» §a" + playerCount + " §7joueurs en jeu",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new UHCServersMenu(bukkitEngine, serverHandler, ServerSelectorMenu.this,
                    uhcServerData -> uhcServerData.getGameMode() == UHCGameMode.ALL_STARS, "AllStars UHC"));
        }
    }
}
