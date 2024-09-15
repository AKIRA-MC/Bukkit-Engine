package fr.akiramc.bukkit.player.listener;

import fr.akiramc.bukkit.BukkitEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@RequiredArgsConstructor
public class FixPlayerListener implements Listener {
    public static final List<Material> FLAG_MATERIALS = List.of(
            Material.APPLE,
            Material.RAW_BEEF,
            Material.RAW_CHICKEN,
            Material.RAW_FISH,
            Material.MUTTON,
            Material.RABBIT,
            Material.GOLDEN_APPLE,
            Material.COOKED_BEEF,
            Material.COOKED_CHICKEN,
            Material.COOKED_FISH,
            Material.COOKED_MUTTON,
            Material.COOKED_RABBIT,
            Material.GOLDEN_CARROT,
            Material.POTION,
            Material.BOW,
            Material.DIAMOND_SWORD,
            Material.IRON_SWORD,
            Material.STONE_SWORD,
            Material.GOLD_SWORD,
            Material.WOOD_SWORD
    );

    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        int currentSlot = player.getInventory().getHeldItemSlot();

        if (itemStack == null || event.getAction().name().contains("LEFT")) {
            return;
        }

        if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getType() == Material.DIAMOND_SWORD
                && itemStack.getItemMeta().getDisplayName().contains("Clic")) {
            return;
        }

        if (FLAG_MATERIALS.contains(itemStack.getType())) {
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
                if (player.getOpenInventory() != null && player.getOpenInventory().getType() != InventoryType.CRAFTING) {
                    ItemStack currentItem = player.getInventory().getItem(currentSlot);
                    player.getInventory().setItem(currentSlot, null);
                    player.getInventory().setItem(currentSlot, currentItem);
                }
            }, 1);
        }
    }
}
