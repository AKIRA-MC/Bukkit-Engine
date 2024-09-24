package fr.akiramc.bukkit.player.command.report;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ReportMenu extends SmallPaginatedMenu {
    private final BukkitEngine bukkitEngine;

    private final Player target;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Report " + target.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ReportType value : ReportType.values()) {
            buttons.put(buttons.size(), new ReportButton(value));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ReportButton extends Button {
        private final ReportType value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(value.getDisplayItem()).setName("§e§l" + value.getName()).setLore(value.getDescription())
                    .addLoreLine(" ")
                    .addLoreLine(CC.CLICK_ME)
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
            if (bukkitPlayer.isReportCooldown()) {
                player.sendMessage(CC.prefix("§cTu dois attendre entre chaque report.", CC.AKIRA_PREFIX));
                return;
            }

            // todo redo
            player.sendMessage(CC.prefix("§fTu as signalé §c" + target.getName() + " §fpour §6§l" + value.getName() + "§f.", CC.AKIRA_PREFIX));
            bukkitPlayer.setReportCooldown(true);
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> bukkitPlayer.setReportCooldown(false), 20 * 60 * 2);
            player.closeInventory();

            API.getReportHandler().createReport(player.getUniqueId(), target.getUniqueId(), value.getName());

            StaffBroadcastPacket packet = new StaffBroadcastPacket(
                    RankWeight.MOD_TEST,
                    CC.prefix("§c" + player.getName() + " §fa report §c" + target.getName() + " §fpour §a" + value.getName() + "§f.", CC.STAFF_PREFIX),
                    "/ptp " + target.getName(),
                    "§eClique pour te téléporter vers le joueur."
            );

            API.getProtocolHandler().sendPacket(packet);
        }
    }
}
