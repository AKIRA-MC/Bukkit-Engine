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
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;

@RequiredArgsConstructor
public class TwoFactorListener implements Listener {
    private final ClientAPI api;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) return;

        if (profile.getTwoFactor().isEnabled()) {
            if (profile.getTwoFactor().getAllowedIp().equals(HashUtils.hash(player.getAddress().getAddress().getHostAddress())))
                return;

            player.sendMessage(CC.prefix("Veuillez vous §eauthentifier§f. §7(/2fa auth <code>)"));
            SitUtil.sit(player, true);
            return;
        }

        if (profile.getRanks().isModerator()) {
            player.sendMessage(CC.prefix("Vous n'avez pas activé la 2fa, veuillez l'§eactiver§f. §7(/2fa setup)"));
            player.sendMessage(CC.prefix("Une fois la 2fa activée, vous pourrez vous §eauthentifier§f en utilisant la commande §6/§e2fa auth §7<code>§f."));
            SitUtil.sit(player, true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        String playerAddress = player.getAddress().getAddress().getHostAddress();
        if (!api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress)) {
            event.setCancelled(true);
        }
    }

    private boolean isCommandAllowed(String command) {
        return command.startsWith("2fa") && !command.startsWith("2fa reset");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void handleEnter(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String playerAddress = player.getAddress().getAddress().getHostAddress();
        if (!api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress) && !this.isCommandAllowed(event.getMessage().replace("/", ""))) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(CC.error("Vous devez vous authentifier avant d'utiliser cette commande."));
        }
    }
}
