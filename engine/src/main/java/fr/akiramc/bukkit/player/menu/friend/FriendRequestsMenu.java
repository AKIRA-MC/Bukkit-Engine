package fr.akiramc.bukkit.player.menu.friend;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class FriendRequestsMenu extends SmallPaginatedMenu {
    private final Menu oldMenu;
    private final Profile profile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return CC.translate(player, "friend_requests_menu_title");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(new HashSet<>(profile.getFriends().getFriendRequests()));

        if (usernames.isEmpty()) {
            buttons.put(2, new EmptyButton());
        }
        for (UUID friendRequest : profile.getFriends().getFriendRequests()) {
            buttons.put(buttons.size(), new FriendRequestButton(profile, usernames.get(friendRequest), friendRequest));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
        if (!viewing) {
            buttons.put(4, new ToggletrueButton());
        }

        return buttons;
    }

    private class FriendRequestButton extends Button {
        private final Profile profile;
        private final String name;
        private final UUID friendRequest;

        public FriendRequestButton(Profile profile, String name, UUID friendRequest) {
            this.profile = profile;
            this.name = name;
            this.friendRequest = friendRequest;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name)
                    .setLore(CC.translateList(player, "friend_requests_manage_lore", name)).setName("§e§l" + name).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendRequestManageMenu(FriendRequestsMenu.this, profile, name, friendRequest));
        }
    }

    private class ToggletrueButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName(CC.translate(player, "friend_requests_manage_settings"))
                    .setLore(CC.translateList(player, "friend_requests_settings_lore", "§a", "§7")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(oldMenu, profile));
        }
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "friend_requests_no_request"))
                    .setLore(CC.translateList(player, "friend_requests_no_request_lore")).toItemStack();
        }
    }
}
