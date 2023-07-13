package fr.rhodless.bukkit.menu.impl;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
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
        return "Demande d'ami de " + name;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new DenyButton());
        buttons.put(14, new AcceptButton());

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 8;
    }

    private class DenyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setName("§c§lRefuser").setDurability(1).setLore(
                    "§fRefuser la demande d'ami de §c" + name,
                    " ",
                    "§4§l» §cCliquez-ici pour refuser"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriendRequest(friendRequest);
            API.getProfileHandler().saveProfile(profile);

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }

    private class AcceptButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setName("§a§lAccepter").setDurability(1).setLore(
                    "§fAccepter la demande d'ami de §a" + name,
                    " ",
                    "§2§l» §aCliquez-ici pour refuser"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriendRequest(friendRequest);
            profile.getFriends().addFriend(friendRequest);
            API.getProfileHandler().saveProfile(profile);

            API.getProfileHandler().loadProfile(friendRequest).whenLoaded(profile1 -> {
                profile1.getFriends().addFriend(player.getUniqueId());
                API.getProfileHandler().saveProfile(profile1);
            });

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
