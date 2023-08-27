package fr.akiramc.bukkit.menu.impl.punishments;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.punishments.PunishmentCategory;
import fr.akiramc.bukkit.punishments.PunishmentTable;
import fr.akiramc.bukkit.punishments.QuickPunishment;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.ClientPunishment;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.github.paperspigot.Title;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PunishmentCategoryListMenu extends PaginatedMenu {
    private final Menu oldMenu;
    private final Profile profile;
    private final PunishmentCategory value;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "SS " + profile.getName();
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (PunishmentTable punishmentTable : PunishmentTable.values()) {
            if (punishmentTable.getCategory().equals(value)) {
                buttons.put(buttons.size(), new PunishmentButton(punishmentTable));
            }
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class PunishmentButton extends Button {
        private final PunishmentTable punishmentTable;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(punishmentTable.getDisplayItem()).setName("§e§l" + punishmentTable.getName()).setLore(
                    "§fPermet de sanctionner le joueur",
                    "§c" + profile.getName() + " §favec la",
                    "§fsanction §e" + punishmentTable.getName() + ".",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("SS" + profile.getName(), getItem(player), PunishmentCategoryListMenu.this, player1 -> {
                Collection<Punishment> targetPunishments = API.getPunishmentHandler().getPunishments(profile.getUniqueId());
                int punishmentsSize = (int) targetPunishments.stream()
                        .filter(punishment -> punishment.getReason().equals(punishment.getReason()))
                        .count();

                int tableSize = punishmentTable.getQuickPunishments().size();
                QuickPunishment quickPunishment = punishmentTable.getQuickPunishments().get(punishmentsSize >= tableSize ? tableSize - 1 : punishmentsSize);

                TextComponent textComponent = new TextComponent(CC.prefix("§aCliquez-ici §fpour confirmer la sanction envers §c" + profile.getName() + "§f."));
                String commandLabel = quickPunishment.getPunishmentType().getCommand();
                textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + commandLabel + " " + profile.getName() + " " +
                        TimeUtil.compactedDuration(quickPunishment.getDuration()) + " " + punishmentTable.getName()));
                textComponent.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                        new TextComponent("§6§l» §eSanction"),
                        new TextComponent("\n §8┃ §fRaison: §e" + punishmentTable.getName()),
                        new TextComponent("\n §8┃ §fDurée: §e" + TimeUtil.getDuration(quickPunishment.getDuration())),
                        new TextComponent("\n §8┃ §fType: §e" + quickPunishment.getPunishmentType().getName()),
                        new TextComponent("\n §8┃ §fJoueur: §e" + profile.getName()),
                        new TextComponent("\n\n§6§l» §eCliquez pour confirmer la sanction.")
                }));
                player1.spigot().sendMessage(textComponent);

                player1.closeInventory();
                player1.sendTitle(new Title("§c§lSanction", "§fRegardez votre §4chat §fpour §cconfirmer", 10, 40, 10));
            }));
        }
    }
}
