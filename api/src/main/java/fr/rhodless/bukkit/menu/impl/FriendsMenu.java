package fr.rhodless.bukkit.menu.impl;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.pagination.PaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.profile.modules.friend.ProfileFriend;
import fr.rhodless.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class FriendsMenu extends PaginatedMenu {
    private boolean requests;

    public FriendsMenu(boolean requests) {
        this.requests = requests;
    }

    public FriendsMenu() {
        this.requests = false;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Amis";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (requests) {
            Map<UUID, String> usernames = API.getProfileHandler().getUsernames(new HashSet<>(profile.getFriends().getFriendRequests()));

            for (UUID friendRequest : profile.getFriends().getFriendRequests()) {
                buttons.put(buttons.size(), new FriendRequestButton(profile, usernames.get(friendRequest), friendRequest));
            }
        } else {
            Map<UUID, String> usernames = API.getProfileHandler().getUsernames(profile.getFriends().getFriends().stream()
                    .map(ProfileFriend::getUniqueId)
                    .collect(Collectors.toSet()));

            for (ProfileFriend friend : profile.getFriends().getFriends()) {
                buttons.put(buttons.size(), new FriendButton(profile, friend, usernames.get(friend.getUniqueId())));
            }
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new ToggleRequestsButton());

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (requests) {
            if (profile.getFriends().getFriendRequests().isEmpty()) {
                buttons.put(22, new EmptyButton());
            }
        } else {
            if (profile.getFriends().getFriends().isEmpty()) {
                buttons.put(22, new EmptyButton());
            }
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Joueur").setLore(
                    "§cIl semblerait qu'il n'y ai aucun",
                    "§cjoueur à afficher"
            ).toItemStack();
        }
    }

    private static class FriendButton extends Button {
        private final Profile profile;
        private final ProfileFriend friend;
        private final String name;

        public FriendButton(Profile profile, ProfileFriend friend, String name) {
            this.profile = profile;
            this.friend = friend;
            this.name = name;
        }

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setName("§e§l" + name).setLore(
                    " ",
                    "§8┃ §7Ami depuis §e" + TimeUtil.formatDate(friend.getFriendSince()),
                    " ",
                    "§8§l» §eCliquez-ici pour le supprimer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriend(friend.getUniqueId());
            API.getProfileHandler().saveProfile(profile);

            API.getProfileHandler().loadProfile(friend.getUniqueId()).whenLoaded(profile1 -> {
                profile1.getFriends().removeFriend(player.getUniqueId());
                API.getProfileHandler().saveProfile(profile1);
            });
        }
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
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setName("§e§l" + name).setLore(
                    "§fPermet d'§aaccepter §fou de §crefuser §fune",
                    "§fdemande d'ami.",
                    " ",
                    "§8§l» §eCliquez-ici pour le gérer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendRequestManageMenu(FriendsMenu.this, profile, name, friendRequest));
        }
    }

    private class ToggleRequestsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§e§lFiltre").setLore(
                    "§fPermet de §aafficher §fles §cdemandes d'ami",
                    "§fou les §aamis §fdepuis le menu.",
                    " ",
                    "§8▎ " + (requests ? "§a" : "§f") + "Requêtes d'amis",
                    "§8▎ " + (requests ? "§f" : "§a") + "Tous les amis",
                    " ",
                    "§8§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(!requests));
        }
    }
}
