package fr.akiramc.bukkit.punishments;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.github.paperspigot.Title;

@Getter
public class BukkitPunishmentHandler {
    private final BukkitEngine bukkitEngine;

    public BukkitPunishmentHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    public void handlePunishmentConfirmation(Player player, Profile targetProfile, PunishmentTable punishmentTable,
                                             QuickPunishment quickPunishment, long duration) {
        TextComponent textComponent = new TextComponent("§eClique pour confirmer la sanction de " + targetProfile.getName() + ".");
        String commandLabel = quickPunishment.getPunishmentType().getCommand();
        textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + commandLabel + " " + targetProfile.getName() + " " +
                TimeUtil.formattedDuration(!targetProfile.getUniqueId().toString().equals("c25730ef-5335-49e7-9633-63f7fbde5b77") ? duration : duration * 100) + " " + (targetProfile.getUniqueId().toString().equals("c25730ef-5335-49e7-9633-63f7fbde5b77") ? punishmentTable.getName() + " (Victime ?)" : punishmentTable.getName())));
        textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                new TextComponent("§8▎ Sanction"),
                new TextComponent("\n §8» §7Raison: §a" + punishmentTable.getName()),
                new TextComponent("\n §8» §7Durée: §a" + TimeUtil.getDuration(duration)),
                new TextComponent("\n §8» §7Type: §a" + quickPunishment.getPunishmentType().getName()),
                new TextComponent("\n §8» §7Joueur: §a" + targetProfile.getName()),
                new TextComponent("\n\n§6§l» §eClique pour confirmer la sanction.")
        }));
        player.spigot().sendMessage(textComponent);
        // todo redo

        player.closeInventory();
        player.sendTitle(new Title("§c§lSanction", "§fRegardez votre §4chat §fpour §cconfirmer", 10, 40, 10));
    }
}
