package fr.akiramc.bukkit.player.listener;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@RequiredArgsConstructor
public class FreezeListener implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onOpen(InventoryOpenEvent event) {
        if (event.getPlayer().hasMetadata("frozen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {

            if (player.hasMetadata("frozen")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {

            if (player.hasMetadata("frozen")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (player.hasMetadata("frozen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (player.hasMetadata("frozen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();

        if (player.hasMetadata("frozen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        if (player.hasMetadata("frozen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("frozen")) {
            player.removeMetadata("frozen", bukkitEngine);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());

                if (profile != null && profile.getRanks().isModerator()) {
                    onlinePlayer.sendMessage(CC.prefix("§4" + player.getName() + "§c s'est déconnecté alors qu'il était freeze.", CC.STAFF_PREFIX));
                }
            }
        }
    }
}
