package fr.akiramc.bukkit.server.listener;

import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.HashUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;

@RequiredArgsConstructor
public class AccessListener implements Listener {
    private final ClientAPI api;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) {
            return;
        }

        if (profile.getDiscordId() == null) {
            SitUtil.sit(player, true);

            player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
            player.sendMessage();
            player.sendMessage(" §8» §9§lCompte Discord non lié...");
            player.sendMessage();
            player.sendMessage("  §7■ §eInfo: §7Lie ton compte Discord pour accéder au serveur.");
            player.sendMessage();
            player.sendMessage(" §f[§a?§f] §fUtilise la commande §6/§elink§f pour les instructions.");
            player.sendMessage(" §f[§9☰§f] §bdiscord.gg/akiramc");
            player.sendMessage();
            player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
            Title.sendTitle(player, 10, 100 * 20 * 60, 10, "§9§lCOMPTE DISCORD", "§7Regardez votre §3chat§7 attentivement.");
            return;
        }

        if (profile.getTwoFactor().isEnabled()) {
            if (profile.getTwoFactor().getAllowedIp().equals(HashUtils.hash(player.getAddress().getAddress().getHostAddress()))) {
                return;
            }

            player.sendMessage(CC.prefix("Veuillez vous §eauthentifier§f en utilisant §6/§e2fa auth <code>", CC.STAFF_PREFIX));
            SitUtil.sit(player, true);
            return;
        }

        if (profile.getRanks().isModerator()) {
            player.sendMessage(CC.prefix("Tu dois activer ta §62FA§f en tant que §9modérateur§f, en utilisant §6/§e2fa setup§f.", CC.STAFF_PREFIX));
            player.sendMessage(CC.prefix("Une fois la §62FA§f activée, tu peux t'§eauthentifier§f en utilisant la commande §6/§e2fa " +
                    "auth <code>§f.", CC.STAFF_PREFIX));
            SitUtil.sit(player, true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        String playerAddress = player.getAddress().getAddress().getHostAddress();
        if (profile.getDiscordId() == null || !api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress)) {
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

        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());
        if (profile.getDiscordId() == null) {
            event.setCancelled(true);
            return;
        }

        if (!api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress)
                && !this.isCommandAllowed(event.getMessage().replace("/", ""))) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("Veuillez vous §eauthentifier§f en utilisant §6/§e2fa auth <code>", CC.STAFF_PREFIX));
        }
    }
}
