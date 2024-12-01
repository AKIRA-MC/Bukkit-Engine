package fr.akiramc.bukkit.player.menu.settings;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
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
        return CC.translate(player, "settings_menu");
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

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName(CC.translate(player, "settings_private_messages"))
                    .setLore(CC.translateList(player, "settings_private_messages_lore",
                            (settings == MessagesSettings.EVERYONE ? "§a" : "§7") + CC.translate(player, "settings_private_messages_1"),
                            (settings == MessagesSettings.FRIENDS ? "§d" : "§7") + CC.translate(player, "settings_private_messages_2"),
                            (settings == MessagesSettings.NOBODY ? "§c" : "§7") + CC.translate(player, "settings_private_messages_3")
                    )).toItemStack();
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

            return new ItemBuilder(Material.NAME_TAG).setName(CC.translate(player, "settings_login"))
                    .setLore(CC.translateList(player, "settings_login_lore",
                            (settings.isJoinAnnouncement() ? "§a" : "§7") + CC.translate(player, "settings_enabled"),
                            (!settings.isJoinAnnouncement() ? "§a" : "§7") + CC.translate(player, "settings_disabled")
                    )).toItemStack();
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
            return new ItemBuilder(Material.PRISMARINE_SHARD).setName(CC.translate(player, "settings_friends"))
                    .setLore(CC.translateList(player, "settings_friends_lore",
                            (profile.getSettings().isFriendRequests() ? "§a" : "§7") + CC.translate(player, "settings_enabled"),
                            (!profile.getSettings().isFriendRequests() ? "§a" : "§7") + CC.translate(player, "settings_disabled")
                    )).toItemStack();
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
            return new ItemBuilder(Material.EXP_BOTTLE).setName(CC.translate(player, "settings_notifications"))
                    .setLore(CC.translateList(player, "settings_notifications_lore",
                            (profile.getSettings().isNotifications() ? "§a" : "§7") + CC.translate(player, "settings_enabled"),
                            (!profile.getSettings().isNotifications() ? "§a" : "§7") + CC.translate(player, "settings_disabled")
                    )).toItemStack();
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
            return new ItemBuilder(Material.NETHER_STAR).setName(CC.translate(player, "settings_games"))
                    .setLore(CC.translateList(player, "settings_games_lore",
                            (profile.getSettings().isGameNotifications() ? "§a" : "§7") + CC.translate(player, "settings_enabled"),
                            (!profile.getSettings().isGameNotifications() ? "§a" : "§7") + CC.translate(player, "settings_disabled")
                    )).toItemStack();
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
