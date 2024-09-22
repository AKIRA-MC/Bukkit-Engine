package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.ClientPunishmentModification;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.util.TimeUtil;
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
                "§7Permet de §amodifier§7 la durée de",
                "§7la sanction",
                " ",
                " §8» §7Durée: §a" + TimeUtil.compactedDuration(duration),
                " ",
                "§6§l» §eClique pour modifier"
        ).toItemStack(), "Nouvelle Durée", TimeUtil.compactedDurationEnglish(duration), (player1, durationStr) -> {
            long duration = TimeUtil.getDuration(durationStr);

            if (duration != 0) {
                this.duration = duration;
                BukkitAPI.getMenuHandler().openMenu(player1, this);
            }
        }));
        buttons.put(13, new AnvilButton(new ItemBuilder(Material.SIGN).setName("§e§lRaison").setLore(
                "§7Permet de §amodifier§7 la raison de",
                "§7votre modification",
                " ",
                " §8» §7Raison: §a" + reason,
                " ",
                "§6§l» §eClique pour modifier"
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
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lValider").setLore(
                    "§7Permet de valider la §amodification§7 de",
                    "§7la sanction",
                    " ",
                    " §8» §7Durée: §a" + TimeUtil.compactedDuration(duration),
                    " §8» §7Raison: §a" + reason,
                    " ",
                    "§6§l» §eClique pour valider"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (reason == null || reason.isEmpty() || reason.equalsIgnoreCase("Aucune Raison")) {
                player.sendMessage(CC.prefix("§cAucune raison spécifiée.", CC.AKIRA_PREFIX));
                return;
            }

            punishment.addModification(new ClientPunishmentModification(player.getUniqueId(), reason, duration, punishment.getDuration()));
            API.getPunishmentHandler().updatePunishment(punishment);

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
