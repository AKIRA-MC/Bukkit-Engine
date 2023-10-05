package fr.akiramc.bukkit.menu.impl.settings;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.settings.MessagesSettings;
import fr.akiramc.shared.profile.modules.settings.ProfileSettings;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class SettingsMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;

    public SettingsMenu(Menu oldMenu) {
        this.oldMenu = oldMenu;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Paramètres";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return buttons;
        }

        buttons.put(0, new MessagesSettingsButton(profile));
        buttons.put(1, new JoinAnnouncementButton(profile));
        buttons.put(2, new FriendRequestsButton(profile));
        buttons.put(3, new NotificationsButton(profile));
        buttons.put(4, new GameNotificationsButton(profile));

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 9;
    }

    @Override
    public void onClose(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        API.getProfileHandler().saveProfile(profile);
    }

    private static class MessagesSettingsButton extends Button {
        private final Profile profile;

        public MessagesSettingsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            MessagesSettings settings = profile.getSettings().getMessagesSettings();

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§e§lMessages Privés").setLore(
                    "§fPermet de modifier la reception de vos",
                    "§fmessages §aprivés§f.",
                    " ",
                    " §8» " + (settings == MessagesSettings.EVERYONE ? "§a" : "§7") + "Tout le monde",
                    " §8» " + (settings == MessagesSettings.FRIENDS ? "§a" : "§7") + "Uniquements vos amis",
                    " §8» " + (settings == MessagesSettings.NOBODY ? "§a" : "§7") + "Aucun joueur",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileSettings settings = profile.getSettings();
            settings.setMessagesSettings(settings.getMessagesSettings().next());

            playSuccess(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class JoinAnnouncementButton extends Button {
        private final Profile profile;

        public JoinAnnouncementButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            ProfileSettings settings = profile.getSettings();

            return new ItemBuilder(Material.NAME_TAG).setName("§e§lAnnonce de Connexion").setLore(
                    "§fPermet de modifier l'envoie de votre",
                    "§aconnexion§f aux autres joueurs.",
                    " ",
                    " §8» " + (settings.isJoinAnnouncement() ? "§a" : "§7") + "Activé",
                    " §8» " + (!settings.isJoinAnnouncement() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileSettings settings = profile.getSettings();
            settings.setJoinAnnouncement(!settings.isJoinAnnouncement());

            playSuccess(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class FriendRequestsButton extends Button {
        private final Profile profile;

        public FriendRequestsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.PRISMARINE_SHARD).setName("§e§lDemandes d'amis").setLore(
                    "§fPermet de modifier la réception de vos",
                    "§fdemandes d'§damis§f.",
                    " ",
                    " §8» " + (profile.getSettings().isFriendRequests() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isFriendRequests() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileSettings settings = profile.getSettings();
            settings.setFriendRequests(!settings.isFriendRequests());

            playSuccess(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class NotificationsButton extends Button {
        private final Profile profile;

        public NotificationsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§e§lNotifications").setLore(
                    "§fPermet d'activer ou de désactiver les",
                    "§fnotifications dans le chat.",
                    " ",
                    " §8» " + (profile.getSettings().isNotifications() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isNotifications() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileSettings settings = profile.getSettings();
            settings.setNotifications(!settings.isNotifications());

            playSuccess(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class GameNotificationsButton extends Button {
        private final Profile profile;

        public GameNotificationsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lNotifications de parties").setLore(
                    "§fPermet d'activer ou de désactiver",
                    "§fl'annonce des parties dans le chat.",
                    " ",
                    " §8» " + (profile.getSettings().isGameNotifications() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isGameNotifications() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileSettings settings = profile.getSettings();
            settings.setGameNotifications(!settings.isGameNotifications());

            playSuccess(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
