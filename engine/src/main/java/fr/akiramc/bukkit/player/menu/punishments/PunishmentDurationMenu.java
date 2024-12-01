package fr.akiramc.bukkit.player.menu.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.punishments.BukkitPunishmentHandler;
import fr.akiramc.bukkit.punishments.PunishmentTable;
import fr.akiramc.bukkit.punishments.QuickPunishment;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PunishmentDurationMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;

    private final Menu oldMenu;
    private final Profile profile;
    private final PunishmentTable punishmentTable;
    private final QuickPunishment punishment;
    private long duration = -2L;

    @Override
    public String getTitle(Player player) {
        return "SS " + profile.getName();
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new HelpButton());

        buttons.put(13, new AnvilButton(getAnvilItem(player), CC.translate(player, "punish_duration_title"),
                TimeUtil.compactedDurationEnglish(punishment.getDuration()), (player1, s) -> {
            long newDuration = TimeUtil.getDuration(s);
            long minimumDuration = punishment.getDuration();
            long maximumDuration = punishment.getExtension();

            if (minimumDuration != -2L && maximumDuration != -2L) {
                if ((newDuration == -1L || newDuration == -2L || newDuration == 0L)) {
                    player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "punish_duration_invalid"));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }

                if (newDuration < minimumDuration) {
                    player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player1, "punish_duration_low", TimeUtil.getDuration(minimumDuration)));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }

                if (newDuration > maximumDuration) {
                    player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player1, "punish_duration_high", TimeUtil.getDuration(maximumDuration)));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }
            }

            duration = newDuration;
            player1.setDisplayName(CC.translate(CC.AKIRA_PREFIX, player1, "punish_duration_confirmation", TimeUtil.getDuration(duration)));
            BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
        }));
        buttons.put(14, new ValidateButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private ItemStack getAnvilItem(Player player) {
        return new ItemBuilder(Material.COMPASS).setName(CC.translate(player, "punish_duration_duration"))
                .setLore(CC.translateList(player, "punish_duration_duration_lore", TimeUtil.getDuration(punishment.getDuration()),
                                TimeUtil.getDuration(punishment.getExtension()), TimeUtil.getDuration(duration))).toItemStack();
    }

    private static class HelpButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName(CC.translate(player, "punish_duration_information"))
                    .setLore(CC.translateList(player, "punish_duration_information_lore")).toItemStack();
        }
    }

    private class ValidateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName(CC.translate(player, "punish_duration_validate"))
                    .setLore(CC.translateList(player, "punish_duration_validate_lore", profile.getName())).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            long minimumDuration = punishment.getDuration();
            long maximumDuration = punishment.getExtension();

            if (minimumDuration != -2L && maximumDuration != -2L) {
                if (duration == -1L || duration == -2L || duration == 0L) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "punish_duration_invalid"));
                    return;
                }

                if (duration < minimumDuration) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "punish_duration_low", TimeUtil.getDuration(minimumDuration)));
                    return;
                }

                if (duration > maximumDuration) {
                    player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "punish_duration_high", TimeUtil.getDuration(maximumDuration)));
                    return;
                }
            }

            BukkitPunishmentHandler punishmentHandler = bukkitEngine.getPunishmentHandler();
            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("SS " + profile.getName(), getItem(player),
                    PunishmentDurationMenu.this, player1 ->
                    punishmentHandler.handlePunishmentConfirmation(player1, profile, punishmentTable, punishment, duration)));
        }
    }
}
