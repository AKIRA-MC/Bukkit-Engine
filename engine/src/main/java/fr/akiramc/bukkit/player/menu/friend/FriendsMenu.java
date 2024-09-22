package fr.akiramc.bukkit.player.menu.friend;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.friend.ProfileFriend;
import fr.akiramc.shared.server.ServerHandler;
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
public class FriendsMenu extends PaginatedMenu {
    private final Menu oldMenu;
    private final Profile profile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Liste d'Amis";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        ServerHandler serverHandler = API.getServerHandler();

        buttons.put(0, new AddButton());

        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(profile.getFriends().getFriends().stream()
                .map(ProfileFriend::getUniqueId)
                .collect(Collectors.toSet()));

        List<ProfileFriend> friends = new ArrayList<>(profile.getFriends().getFriends());
        friends.sort((o1, o2) -> Boolean.compare(serverHandler.isPlayerOnline(o2.getUniqueId()), serverHandler.isPlayerOnline(o1.getUniqueId())));
        for (ProfileFriend friend : friends) {
            buttons.put(buttons.size(), new FriendButton(profile, friend, usernames.get(friend.getUniqueId())));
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
            buttons.put(4, new ToggleRequestsButton());
        }

        return buttons;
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
            boolean online = API.getServerHandler().isPlayerOnline(friend.getUniqueId());
            String dateFormat = TimeUtil.formatDate(friend.getFriendSince());
            dateFormat = dateFormat.substring(0, dateFormat.length() - 6);

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(" §8» §7Ami depuis: §e" + dateFormat);
            lore.add(" §8» §7Status : " + (online ? "§aEn ligne" : "§cHors ligne"));
            lore.add(" ");
            if (!viewing) {
                lore.add("§6§l» §eTouche-drop: §cSupprimer");
            }

            return new ItemBuilder(Material.SKULL_ITEM).setAmount(online ? 1 : 0).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name)
                    .setName("§6§l" + name).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            boolean viewing = !profile.getUniqueId().equals(player.getUniqueId());
            ProfileHandler profileHandler = API.getProfileHandler();

            if (viewing) {
                return;
            }

            if (clickType == ClickType.DROP) {
                profile.getFriends().removeFriend(friend.getUniqueId());
                profileHandler.saveProfile(profile);

                profileHandler.loadProfile(friend.getUniqueId(), profile1 -> {
                    profile1.getFriends().removeFriend(player.getUniqueId());
                    profileHandler.saveProfile(profile1);
                });
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class ToggleRequestsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§6§lParamètre").setLore(
                    "§7Permet de afficher les",
                    "§7demandes d'ami ou les amis",
                    "§7depuis le menu.",
                    " ",
                    " §8» §7Demandes d'amis",
                    " §8» §aListe d'amis",
                    " ",
                    "§6§l» §eClique pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
            BukkitAPI.getMenuHandler().openMenu(player, new FriendRequestsMenu(oldMenu, profile));
        }
    }

    private static class AddButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§a§lAjouter un Ami").setLore(
                    "§7Vous pouvez ajouter un ami",
                    "§7en utilisant la commande",
                    "§b/friend add <joueur>§7.",
                    " ",
                    "§6§l» §eClique pour ajouter"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
            player.sendMessage("§7┃ §7[§e!§7] §fUtilisez §6/§efriend add §7<joueur> §fpour ajouter un §dami§f.");
        }
    }
}
