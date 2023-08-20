package fr.rhodless.bukkit.menu.impl.punishments;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.AnvilButton;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.punishment.ClientPunishmentModification;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class EditPunishmentMenu extends GlassMenu {
    private final Menu oldMenu;
    private final Punishment punishment;

    private long duration;
    private String reason;

    public EditPunishmentMenu(Menu oldMenu, Punishment punishment) {
        this.oldMenu = oldMenu;
        this.punishment = punishment;

        this.duration = punishment.getDuration();
        this.reason = "Aucune Raison";
    }

    @Override
    public String getTitle(Player player) {
        return "Nouvelle Modification";
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new AnvilButton(new ItemBuilder(Material.WATCH).setName("§e§lNouvelle Durée").setLore(
                "§fPermet de §amodifier§f la durée de",
                "§fla sanction",
                " ",
                "§8┃ §7Durée : §a" + TimeUtil.compactedDuration(duration),
                " ",
                "§6§l» §eCliquez-ici pour modifier"
        ).toItemStack(), "Nouvelle Durée", TimeUtil.compactedDuration(duration), (player1, durationStr) -> {
            long duration = TimeUtil.getDuration(durationStr);

            if (duration != 0) {
                this.duration = duration;
                BukkitAPI.getMenuHandler().openMenu(player1, this);
            }
        }));
        buttons.put(13, new AnvilButton(new ItemBuilder(Material.SIGN).setName("§e§lRaison").setLore(
                "§fPermet de §amodifier§f la raison de",
                "§fvotre modification",
                " ",
                "§8┃ §7Raison : §a" + reason,
                " ",
                "§6§l» §eCliquez-ici pour modifier"
        ).toItemStack(), "Raison", reason, (player1, reason) -> {
            this.reason = reason;

            BukkitAPI.getMenuHandler().openMenu(player1, this);
        }));
        buttons.put(14, new ValidateButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class ValidateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§a§lValider").setLore(
                    "§fPermet de valider la §amodification§f de",
                    "§fla sanction",
                    " ",
                    "§8┃ §7Durée : §a" + TimeUtil.compactedDuration(duration),
                    "§8┃ §7Raison : §a" + reason,
                    " ",
                    "§6§l» §eCliquez-ici pour valider"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            punishment.addModification(new ClientPunishmentModification(player.getUniqueId(), reason, duration, punishment.getDuration()));
            API.getPunishmentHandler().updatePunishment(punishment);

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
