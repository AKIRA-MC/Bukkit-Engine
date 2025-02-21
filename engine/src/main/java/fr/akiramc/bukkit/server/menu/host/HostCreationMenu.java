package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.ModeHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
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

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ModeHandler modeHandler = API.getModeHandler();

        for (Mode mode : modeHandler.getModes().stream().sorted(Comparator.comparingInt(Mode::getPriority)).toList()) {
            boolean invisible = mode.isInvisible() && !profile.getRanks().hasPermission(RankWeight.ADMIN) && !mode.hasPermission(player.getUniqueId());
            if (!mode.isHostable() || invisible) {
                continue;
            }

            buttons.put(buttons.size(), new GameModeButton(mode));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class GameModeButton extends Button {
        private final Mode gameMode;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(getDisplayItem(player)).setName("§6§l" + gameMode.getDisplayName()).setLore(
                    "§7Permet de créer un serveur §a" + gameMode.getType().getName(),
                    "§7avec le mode §b" + gameMode.getDisplayName(),
                    " ",
                    "§6§l» §eClique pour créer un serveur"
            ).toItemStack();
        }

        private ItemStack getDisplayItem(Player player) {
            String displayItem = gameMode.getDisplayItem();

            Heads head = Heads.fromName(displayItem);
            if (head != null) {
                return head.createItemStack(player);
            }

            Material material = Material.matchMaterial(displayItem);
            if (material != null) {
                return new ItemStack(material);
            }

            return new ItemStack(Material.BARRIER);
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            if (!gameMode.isEnable() && !gameMode.hasPermission(player.getUniqueId()) && !profile.getRanks().hasPermission(RankWeight.ADMIN)) {
                player.sendMessage(CC.prefix("§cLe mode de jeu §l" + gameMode.getName() + "§c n'est pas disponible.", CC.AKIRA_PREFIX));
                return;
            }

            if (!profile.getRanks().hasPermission(gameMode.getWeight()) && !gameMode.hasPermission(player.getUniqueId())) {
                player.sendMessage(CC.prefix("§cTu n'as pas la permission de créer un serveur avec le mode de jeu §l" + gameMode.getName() + "§c.", CC.AKIRA_PREFIX));
                return;
            }

            if (gameMode.isBlacklist(player.getUniqueId())) {
                player.sendMessage(CC.prefix("§cTu ne peux pas créer de serveur avec le mode de jeu §l" + gameMode.getName() + "§c.", CC.AKIRA_PREFIX));
                return;
            }

            String enoughCredit = gameMode.getPrice().getType().hasEnoughCredit(profile, gameMode);
            if (enoughCredit != null) {
                player.sendMessage(enoughCredit);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new HostSettingsMenu(bukkitEngine, serverHandler, HostCreationMenu.this, gameMode));
        }
    }
}
