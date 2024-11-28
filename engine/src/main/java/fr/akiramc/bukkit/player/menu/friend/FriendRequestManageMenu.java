package fr.akiramc.bukkit.player.menu.friend;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FriendRequestManageMenu extends GlassMenu {
    private final Menu oldMenu;

    private final Profile profile;
    private final String name;
    private final UUID friendRequest;

    public FriendRequestManageMenu(Menu oldMenu, Profile profile, String name, UUID friendRequest) {
        this.oldMenu = oldMenu;
        this.profile = profile;
        this.name = name;
        this.friendRequest = friendRequest;
    }

    @Override
    public String getTitle(Player player) {
        return CC.translate(player, "friend_request_manage_title", name);
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new DenyButton());
        buttons.put(14, new AcceptButton());

        buttons.put(22, new BackButton(oldMenu));

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 7;
    }

    private class DenyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setName(CC.translate(player, "friend_request_manage_deny")).setDurability(1)
                    .setLore(CC.translateList(player, "friend_request_manage_deny_lore", name)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriendRequest(friendRequest);
            API.getProfileHandler().saveProfile(profile);

            player.sendMessage(CC.translate(player, "friend_deny_message", name));
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }

    private class AcceptButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setName(CC.translate(player, "friend_request_manage_accept")).setDurability(10)
                    .setLore(CC.translateList(player, "friend_request_manage_accept_lore", name)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriendRequest(friendRequest);
            profile.getFriends().addFriend(friendRequest);
            API.getProfileHandler().saveProfile(profile);

            player.sendMessage(CC.translate(player, "friend_add_message", name));

            API.getProfileHandler().loadProfile(friendRequest, profile1 -> {
                profile1.getFriends().addFriend(player.getUniqueId());
                API.getProfileHandler().saveProfile(profile1);

                String message = API.getTranslationHandler().getTranslation(profile1, "friend_add_message", profile.getName());
                API.getProtocolHandler().sendPacket(new MessageSendPacket(profile1.getUniqueId(), message));
            });

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}