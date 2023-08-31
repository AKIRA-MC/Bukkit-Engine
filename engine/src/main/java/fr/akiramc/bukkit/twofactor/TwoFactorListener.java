package fr.akiramc.bukkit.twofactor;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.SitUtil;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.HashUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleEnterEvent;

@RequiredArgsConstructor
public class TwoFactorListener implements Listener {
    private final ClientAPI api;

    //TODO: add link to cancelled

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) return;

        if (profile.getTwoFactor().isEnabled()) {
            if (profile.getTwoFactor().getAllowedIp().equals(HashUtils.hash(player.getAddress().getAddress().getHostAddress()))) return;

            player.sendMessage(CC.prefix("Vous venez de changer d'ip, veuillez vous §eauthentifier§f. §7(/2fa auth <code>)"));
            SitUtil.sit(player, true);
            return;
        }

        if (profile.getRanks().isModerator()) {
            player.sendMessage(CC.prefix("Vous n'avez pas activé la 2fa, veuillez l'§eactiver§f. §7(/2fa setup)"));
            player.sendMessage(CC.prefix("Une fois la 2fa activée, vous pourrez vous §eauthentifier§f en utilisant la commande §6/§e2fa auth §7<code>§f."));
            SitUtil.sit(player, true);
        }
    }

    private boolean isNotAuthenticated(Player player) {
        if (player.hasMetadata("NPC")) return false;

        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) return false;

        if (profile.getTwoFactor().isEnabled()) {
            return !profile.getTwoFactor().getAllowedIp().equals(HashUtils.hash(player.getAddress().getAddress().getHostAddress()));
        }

        return profile.getRanks().isModerator();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (this.isNotAuthenticated(player)) {
            event.setCancelled(true);
        }
    }

    private boolean isCommandAllowed(String command) {
        return command.startsWith("2fa") && !command.startsWith("2fa reset");
    }

//    @EventHandler(priority = EventPriority.LOWEST)
//    public void handlePlayerMove(PlayerMoveEvent event) {
//        Player player = event.getPlayer();
//
//        Location from = event.getFrom();
//        Location to = event.getTo();
//
//        if (this.isAuth(player)) {
//            if ((from.getX() != to.getX()) || (from.getZ() != to.getZ())) {
//                player.teleport(from);
//            }
//        }
//    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleBlockBreak(BlockBreakEvent event) {
        if (this.isNotAuthenticated(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleBlockPlace(BlockPlaceEvent event) {
        if (this.isNotAuthenticated(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleInteract(PlayerInteractEvent event) {
        if (this.isNotAuthenticated(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleInventoryClick(InventoryClickEvent event) {
        if (this.isNotAuthenticated((Player) event.getWhoClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleInventoryClick(InventoryCreativeEvent event) {
        if (this.isNotAuthenticated((Player) event.getWhoClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleEnter(VehicleEnterEvent event) {
        if (!(event.getEntered() instanceof Player)) return;
        if (this.isNotAuthenticated((Player) event.getEntered())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleEnter(PlayerCommandPreprocessEvent event) {
        if (this.isNotAuthenticated(event.getPlayer()) && !this.isCommandAllowed(event.getMessage().replace("/", ""))) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(CC.error("Vous devez vous authentifier avant d'utiliser cette commande !"));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (this.isNotAuthenticated(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (this.isNotAuthenticated(player)) {
            event.setCancelled(true);
        }
    }


    @EventHandler(priority = EventPriority.NORMAL)
    public void handleChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (!this.isNotAuthenticated(player)) return;

        event.setCancelled(true);
    }
}
