package fr.akiramc.bukkit.player.listener;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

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
            Material.BOW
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

        if (FLAG_MATERIALS.contains(itemStack.getType())) {
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
                if (player.getOpenInventory() != null && player.getOpenInventory().getType() != InventoryType.CRAFTING) {
                    player.getInventory().setHeldItemSlot(currentSlot == 0 ? 1 : 0);
                }
            }, 1);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player damager && event.getEntity() instanceof Player) {
            EngineBukkitPlayer enginePlayer = bukkitEngine.getPlayerHandler().getPlayer(damager);
            long lastHit = enginePlayer.getLastHit();

            // ghost hits fix
            if (lastHit != -1 && System.currentTimeMillis() - lastHit < 450) {
                double difference = event.getDamage() - calculateDamage(damager.getInventory().getItemInHand(), damager, (Player) event.getEntity());
                if (difference < -3.5) {
                    event.setCancelled(true);
                    return;
                }
            }
            enginePlayer.setLastHit(System.currentTimeMillis());
        }

        if (event.getDamager() instanceof FishHook fishHook && fishHook.getShooter() instanceof Player) {
            event.setDamage(0.0D);
        }
    }

    public static double calculateDamage(ItemStack itemStack, Player attacker, Player target) {
        double baseDamage = 0;
        Material material = itemStack.getType();

        if (material == Material.DIAMOND_SWORD) {
            baseDamage = 7;
        } else if (material == Material.IRON_SWORD) {
            baseDamage = 6;
        } else if (material == Material.STONE_SWORD) {
            baseDamage = 5;
        } else if (material == Material.GOLD_SWORD) {
            baseDamage = 4;
        } else if (material == Material.WOOD_SWORD) {
            baseDamage = 4;
        }

        if (material == Material.DIAMOND_AXE) {
            baseDamage = 9;
        } else if (material == Material.IRON_AXE) {
            baseDamage = 9;
        } else if (material == Material.STONE_AXE) {
            baseDamage = 9;
        } else if (material == Material.GOLD_AXE) {
            baseDamage = 7;
        } else if (material == Material.WOOD_AXE) {
            baseDamage = 7;
        }

        if (material == Material.DIAMOND_PICKAXE) {
            baseDamage = 5;
        } else if (material == Material.IRON_PICKAXE) {
            baseDamage = 5;
        } else if (material == Material.STONE_PICKAXE) {
            baseDamage = 5;
        } else if (material == Material.GOLD_PICKAXE) {
            baseDamage = 3;
        } else if (material == Material.WOOD_PICKAXE) {
            baseDamage = 3;
        }

        int sharpnessLevel = itemStack.getEnchantmentLevel(Enchantment.DAMAGE_ALL);
        baseDamage += 1.25 * sharpnessLevel;

        if (attacker.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE)) {
            int strengthLevel = attacker.getActivePotionEffects().stream()
                    .filter(e -> e.getType().equals(PotionEffectType.INCREASE_DAMAGE))
                    .mapToInt(e -> e.getAmplifier() + 1)
                    .max()
                    .orElse(0);
            baseDamage += 3 * (strengthLevel + 1);
        }

        if (attacker.hasPotionEffect(PotionEffectType.WEAKNESS)) {
            int weaknessLevel = attacker.getActivePotionEffects().stream()
                    .filter(e -> e.getType().equals(PotionEffectType.WEAKNESS))
                    .mapToInt(e -> e.getAmplifier() + 1)
                    .max()
                    .orElse(0);
            baseDamage -= 4 * (weaknessLevel + 1);
        }

        // Apply critical hit
        if (attacker.getFallDistance() > 0 && !attacker.isOnGround() && !attacker.isInsideVehicle()) {
            baseDamage *= 1.5;
        }
        return baseDamage + 1;
    }

    @SneakyThrows
    public String toString(EntityDamageEvent event) {
        Field field = EntityDamageEvent.class.getDeclaredField("modifiers");
        field.setAccessible(true);
        Map<EntityDamageEvent.DamageModifier, Double> modifiers = (Map<EntityDamageEvent.DamageModifier, Double>) field.get(event);
        return "EntityDamageEvent{entity=" + event.getEntity() + ", damage=" + event.getDamage() + ", modifiers=" + modifiers + "}";
    }
}
