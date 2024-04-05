package fr.akiramc.bukkit.player.menu.settings;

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

import java.lang.reflect.Constructor;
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
    public void onClose(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        API.getProfileHandler().saveProfile(profile);
    }

    public static class MessagesSettingsButton extends Button {
        private final Profile profile;

        public MessagesSettingsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            MessagesSettings settings = profile.getSettings().getMessagesSettings();

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§6§lMessages Privés").setLore(
                    "§7Permet de modifier la reception",
                    "§7de vos messages §bprivés§7.",
                    " ",
                    " §8» " + (settings == MessagesSettings.EVERYONE ? "§a" : "§7") + "Tout le monde",
                    " §8» " + (settings == MessagesSettings.FRIENDS ? "§a" : "§7") + "Uniquements vos amis",
                    " §8» " + (settings == MessagesSettings.NOBODY ? "§a" : "§7") + "Aucun joueur",
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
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

    public static class JoinAnnouncementButton extends Button {
        private final Profile profile;

        public JoinAnnouncementButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            ProfileSettings settings = profile.getSettings();

            return new ItemBuilder(Material.NAME_TAG).setName("§6§lAnnonce de Connexion").setLore(
                    "§7Permet de modifier l'envoie de",
                    "§7votre §bconnexion§7 aux autres",
                    "§7joueurs.",
                    " ",
                    " §8» " + (settings.isJoinAnnouncement() ? "§a" : "§7") + "Activé",
                    " §8» " + (!settings.isJoinAnnouncement() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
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

    public static class FriendRequestsButton extends Button {
        private final Profile profile;

        public FriendRequestsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.PRISMARINE_SHARD).setName("§6§lDemandes d'amis").setLore(
                    "§7Permet de modifier la réception",
                    "§7de vos demandes d'§bamis§7.",
                    " ",
                    " §8» " + (profile.getSettings().isFriendRequests() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isFriendRequests() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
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

    public static class NotificationsButton extends Button {
        private final Profile profile;

        public NotificationsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§6§lNotifications").setLore(
                    "§7Permet d'activer ou de désactiver",
                    "§7les notifications dans le chat.",
                    " ",
                    " §8» " + (profile.getSettings().isNotifications() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isNotifications() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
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

    public static class GameNotificationsButton extends Button {
        private final Profile profile;

        public GameNotificationsButton(Profile profile) {
            this.profile = profile;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§6§lAnnonces de Parties").setLore(
                    "§7Permet d'activer ou de désactiver",
                    "§7l'annonce des parties dans le",
                    "§7chat.",
                    " ",
                    " §8» " + (profile.getSettings().isGameNotifications() ? "§a" : "§7") + "Activé",
                    " §8» " + (!profile.getSettings().isGameNotifications() ? "§a" : "§7") + "Désactivé",
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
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
