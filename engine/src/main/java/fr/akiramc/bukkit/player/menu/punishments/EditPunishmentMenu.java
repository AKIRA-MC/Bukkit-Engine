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
        this.reason = "None";
    }

    @Override
    public String getTitle(Player player) {
        return CC.translate(player, "edit_punishment");
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new AnvilButton(new ItemBuilder(Material.WATCH).setName(CC.translate(player, "edit_punishment_new_duration"))
                .setLore(CC.translateList(player, "edit_punishment_new_duration_lore", TimeUtil.compactedDuration(duration)))
                .toItemStack(), CC.translate(player, "edit_punishment_new_duration_title"), TimeUtil.compactedDurationEnglish(duration),
                (player1, durationStr) -> {
                    long duration = TimeUtil.getDuration(durationStr);

                    if (duration != 0) {
                        this.duration = duration;
                        BukkitAPI.getMenuHandler().openMenu(player1, this);
                    }
                }));
        buttons.put(13, new AnvilButton(new ItemBuilder(Material.SIGN).setName(CC.translate(player, "edit_punishment_reason"))
                .setLore(CC.translateList(player, "edit_punishment_reason_lore", reason)).toItemStack(),
                CC.translate(player, "edit_punishment_reason_title"), reason, (player1, reason) -> {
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
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName(CC.translate(player, "edit_punishment_validate"))
                    .setLore(CC.translateList(player, "edit_punishment_validate_lore", TimeUtil.compactedDuration(duration), reason)).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            if (reason == null || reason.isEmpty() || reason.equalsIgnoreCase("None")) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "punish_empty"));
                return;
            }

            punishment.addModification(new ClientPunishmentModification(player.getUniqueId(), reason, duration, punishment.getDuration()));
            API.getPunishmentHandler().updatePunishment(punishment);

            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }
}
