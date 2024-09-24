package fr.akiramc.bukkit.player.menu.friend;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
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
        return "Demande d'ami de " + name;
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
            return new ItemBuilder(Material.INK_SACK).setName("§c§lRefuser").setDurability(1).setLore(
                    "§7Refuser la demande d'ami de §c" + name,
                    " ",
                    "§4§l» §cClique pour refuser"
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
            return new ItemBuilder(Material.INK_SACK).setName("§a§lAccepter").setDurability(10).setLore(
                    "§7Accepter la demande d'ami de §a" + name,
                    " ",
                    "§2§l» §aClique pour refuser"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            profile.getFriends().removeFriendRequest(friendRequest);
            profile.getFriends().addFriend(friendRequest);
            API.getProfileHandler().saveProfile(profile);

            player.sendMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");
            player.sendMessage();
            player.sendMessage(" §8» §a§lNouvel ami ajouté !");
            player.sendMessage();
            player.sendMessage("  §7■ §eInfo: §b" + name + " §7est désormais votre ami.");
            player.sendMessage(" §f[§a?§f] §aVous êtes désormais tous les deux amis.");
            player.sendMessage();
            player.sendMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");

            API.getProfileHandler().loadProfile(friendRequest, profile1 -> {
                profile1.getFriends().addFriend(player.getUniqueId());
                API.getProfileHandler().saveProfile(profile1);

                String message = String.join("\n", List.of(
                        "§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+",
                        " ",
                        " §8» §a§lNouvel ami ajouté !",
                        " ",
                        "  §7■ §eInfo: §b" + profile1.getName() + " §7est désormais votre ami.",
                        " §f[§a?§f] §aVous êtes désormais tous les deux amis.",
                        " ",
                        "§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+"
                ).toArray(new String[0]));

                API.getProtocolHandler().sendPacket(new MessageSendPacket(profile1.getUniqueId(), message));
            });

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}