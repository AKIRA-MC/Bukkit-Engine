package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCGameMode;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class HostCreationMenu extends SmallPaginatedMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Création de Serveur";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new GameModeButton(UHCGameMode.JJK, Heads.GOJO.createItemStack(player)));
        buttons.put(1, new GameModeButton(UHCGameMode.WANO, Heads.LUFFY.createItemStack(player)));
        buttons.put(2, new GameModeButton(UHCGameMode.ALL_STARS, Heads.TANJIRO.createItemStack(player)));

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class GameModeButton extends Button {
        private final UHCGameMode gameMode;
        private final ItemStack item;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(item).setName("§6§l" + gameMode.getCustomName()).setLore(
                    "§7Permet de créer un serveur §aUHC",
                    "§7avec le mode §b" + gameMode.getCustomName(),
                    " ",
                    "§f§l» §eCliquez pour créer un serveur"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            String enoughCredit = gameMode.getCustomHostCurrency().hasEnoughCredit(profile);
            if (enoughCredit != null) {
                player.sendMessage(enoughCredit);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new HostSettingsMenu(bukkitEngine, serverHandler, HostCreationMenu.this, gameMode));
        }
    }
}
