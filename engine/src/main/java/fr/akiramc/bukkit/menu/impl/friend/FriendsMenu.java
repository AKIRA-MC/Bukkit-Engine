package fr.akiramc.bukkit.menu.impl.friend;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.impl.ProfileMenu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.friend.ProfileFriend;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class FriendsMenu extends ReducedPaginatedMenu {
    private final Profile profile;
    private final boolean requests;
    private final Guild guild;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return requests ? "Requêtes d'amis" : "Amis";
    }

    @Override
    public int getGlassColor() {
        return requests ? 5 : 14;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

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

        buttons.put(2, new ProfileMenu.ProfileButton(profile, false, guild));
        buttons.put(3, new ProfileMenu.FriendsButton(profile, true, guild));
        buttons.put(4, new ProfileMenu.GuildButton(profile, false, guild));
        buttons.put(5, new ProfileMenu.BlockedPlayersButton(profile, false, guild));
        buttons.put(6, new ProfileMenu.BlacklistButton(profile, false, guild));

        boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());

        if (!viewing) {
            buttons.put(18, new ToggleRequestsButton());
        }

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
                    "§cIl semblerait qu'il n'y ait aucun",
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
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(" §8» §7Ami depuis : §e" + TimeUtil.formatDate(friend.getFriendSince()));
            lore.add(" §8» §7Status : " + (API.getServerHandler().isPlayerOnline(friend.getUniqueId()) ? "§aEn ligne" : "§cHors ligne"));
            if (!viewing) {
                lore.add(" ");
                lore.add("§6§l» §eTouche-drop : §cSupprimer");
            }

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name)
                    .setName("§e§l" + name).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());

            if (viewing) {
                return;
            }

            if (clickType == ClickType.DROP) {
                profile.getFriends().removeFriend(friend.getUniqueId());
                API.getProfileHandler().saveProfile(profile);

                API.getProfileHandler().loadProfile(friend.getUniqueId(), profile1 -> {
                    profile1.getFriends().removeFriend(player.getUniqueId());
                    API.getProfileHandler().saveProfile(profile1);
                });
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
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
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setLore(
                    "§fPermet d'§aaccepter §fou de §crefuser §fune",
                    "§fdemande d'ami.",
                    " ",
                    "§6§l» §eCliquez-ici pour le gérer"
            ).setName("§e§l" + name).toItemStack();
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
                    " §8» " + (requests ? "§a" : "§f") + "Requêtes d'amis",
                    " §8» " + (requests ? "§f" : "§a") + "Tous les amis",
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
            BukkitAPI.getMenuHandler().openMenu(player, new FriendsMenu(profile, !requests, guild));
        }
    }
}
