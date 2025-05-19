package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.price.ModePrice;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class HostSettingsMenu extends SmallPaginatedMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    private final Menu oldMenu;
    private final Mode gameMode;

    private boolean privateHost;
    private boolean mumble = false;
    private boolean vanillaMap = false;
    private boolean devMode = false;

    public HostSettingsMenu(BukkitEngine bukkitEngine, ServerHandler serverHandler, Menu oldMenu, Mode gameMode) {
        this.bukkitEngine = bukkitEngine;
        this.serverHandler = serverHandler;
        this.oldMenu = oldMenu;
        this.gameMode = gameMode;
        this.privateHost = gameMode.isOnlyPrivate();
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Host » " + gameMode.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new HostPrivacyButton());
        if (gameMode instanceof UHCMode) {
            buttons.put(buttons.size(), new MumbleButton());
        }

        boolean devMode = gameMode.isDevMode() && (profile.getRanks().hasPermission(RankWeight.ADMIN) || gameMode.hasPermission(player.getUniqueId()));
        if (devMode) {
            buttons.put(buttons.size(), new DevModeButton());
        }

        buttons.put(buttons.size(), new ConfirmButton());

        return buttons;
    }

    private class HostPrivacyButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            boolean onlyPrivate = gameMode.isOnlyPrivate() && !profile.getRanks().hasPermission(RankWeight.ADMIN) && !gameMode.hasPermission(player.getUniqueId());

            return new ItemBuilder(Material.INK_SACK).setDurability(privateHost ? 1 : 10).setName("§6§lAccessibilité").setLore(
                    "§7Permet de rendre le serveur",
                    "§cprivé §7ou §apublic",
                    " ",
                    " §8» " + (onlyPrivate ? "§c§m" : privateHost ? "§7" : "§a") + "Serveur Public",
                    " §8» " + (privateHost ? "§a" : "§7") + "Serveur Privé",
                    " ",
                    "§6§l» §eClique pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            boolean onlyPrivate = gameMode.isOnlyPrivate() && !profile.getRanks().hasPermission(RankWeight.ADMIN) && !gameMode.hasPermission(player.getUniqueId());

            if (onlyPrivate) {
                return;
            }

            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1, 1);
            privateHost = !privateHost;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class MumbleButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.MUMBLE.createItemStack(player)).setName("§b§lMumble").setLore(
                    "§7Permet d'§aactiver§7 ou de",
                    "§cdésactiver §7le mumble",
                    "§7automatisé sur votre §bpartie§f.",
                    " ",
                    " §8» §7Mumble: " + (mumble ? "§aActivé" : "§cDésactivé"),
                    " ",
                    "§6§l» §eClique pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            if (profile.getRanks().hasPermission(RankWeight.RESP)) {
                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1, 1);
                mumble = !mumble;
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class DevModeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(devMode ? Material.COMMAND_MINECART : Material.HOPPER_MINECART).setName("§6§lMode Développement").setLore(
                    "§7Permet d'§aactiver§7 ou de",
                    "§cdésactiver §7le mode développement",
                    "§7sur votre §bpartie§f.",
                    " ",
                    " §8» §7Mode Développement: " + (devMode ? "§aActivé" : "§cDésactivé"),
                    " ",
                    "§6§l» §eClique pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1, 1);
            devMode = !devMode;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class ConfirmButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lConfirmer §2§l✔").setLore(
                    "§7Permet de confirmer la création",
                    "§7de votre serveur",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            ModePrice modePrice = gameMode.getPrice();
            String enoughCredit = modePrice.getType().hasEnoughCredit(profile, gameMode);
            if (enoughCredit != null && modePrice.isEnable()) {
                player.sendMessage(enoughCredit);
                return;
            }

            player.closeInventory();
            if (serverHandler.createHost(player, gameMode, gameMode.getServiceName() + (devMode ? "-Dev" : ""), privateHost, mumble, vanillaMap)) {
                //gameMode.getCustomHostCurrency().removeCredit(profile);
            }
        }
    }
}
