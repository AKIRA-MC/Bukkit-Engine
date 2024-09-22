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

        buttons.put(13, new AnvilButton(getAnvilItem(), "Choisir une durée",
                TimeUtil.compactedDurationEnglish(punishment.getDuration()), (player1, s) -> {
            long newDuration = TimeUtil.getDuration(s);
            long minimumDuration = punishment.getDuration();
            long maximumDuration = punishment.getExtension();

            if (minimumDuration != -2L && maximumDuration != -2L) {
                if ((newDuration == -1L || newDuration == -2L || newDuration == 0L)) {
                    player1.sendMessage(CC.prefix("§cLa durée rentrée n'est pas valide.", CC.AKIRA_PREFIX));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }

                if (newDuration < minimumDuration) {
                    player1.sendMessage(CC.prefix("§cLa durée doit être supérieure à §4" + TimeUtil.getDuration(minimumDuration) + "§c.", CC.AKIRA_PREFIX));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }

                if (newDuration > maximumDuration) {
                    player1.sendMessage(CC.prefix("§cLa durée doit être inférieure à §4" + TimeUtil.getDuration(maximumDuration) + "§c.", CC.AKIRA_PREFIX));
                    BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
                    return;
                }
            }

            duration = newDuration;
            player1.sendMessage(CC.prefix("Tu as choisi une durée de §6" + TimeUtil.getDuration(duration) + "§f.", CC.AKIRA_PREFIX));
            BukkitAPI.getMenuHandler().openMenu(player1, PunishmentDurationMenu.this);
        }));
        buttons.put(14, new ValidateButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private ItemStack getAnvilItem() {
        return new ItemBuilder(Material.COMPASS).setName("§6§lDurée").setLore(
                "§8┃ Informations:",
                " §8» §7Minimum: §e" + TimeUtil.getDuration(punishment.getDuration()),
                " §8» §7Maximum: §e" + TimeUtil.getDuration(punishment.getExtension()),
                " §8» §7Durée: §e" + TimeUtil.getDuration(duration),
                " ",
                "§6§l» §eClique pour changer la durée"
        ).toItemStack();
    }

    private static class HelpButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§6§lInformations").setLore(
                    "§8┃ Durées:",
                    " §8» §7Permanent: §cPerm",
                    " §8» §71 an: §e1Y",
                    " §8» §71 mois: §e1M",
                    " §8» §71 jour: §e1d",
                    " §8» §71 heure: §e1h",
                    " §8» §71 minute: §e1m",
                    " §8» §71 seconde: §e1s",
                    " ",
                    "§6§l» §eTout autre format sera refusé"
            ).toItemStack();
        }
    }

    private class ValidateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lValider").setLore(
                    "§7Permet de valider la §esanction§7 sur",
                    "§7le joueur §a" + profile.getName() + "§7.",
                    " ",
                    "§6§l» §eClique pour valider la sanction"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            long minimumDuration = punishment.getDuration();
            long maximumDuration = punishment.getExtension();

            if (minimumDuration != -2L && maximumDuration != -2L) {
                if (duration == -1L || duration == -2L || duration == 0L) {
                    player.sendMessage(CC.prefix("§cLa durée rentrée n'est pas valide.", CC.AKIRA_PREFIX));
                    return;
                }

                if (duration < minimumDuration) {
                    player.sendMessage(CC.prefix("§cLa durée doit être supérieure à §4" + TimeUtil.getDuration(minimumDuration) + "§c.", CC.AKIRA_PREFIX));
                    return;
                }

                if (duration > maximumDuration) {
                    player.sendMessage(CC.prefix("§cLa durée doit être inférieure à §4" + TimeUtil.getDuration(maximumDuration) + "§c.", CC.AKIRA_PREFIX));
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
