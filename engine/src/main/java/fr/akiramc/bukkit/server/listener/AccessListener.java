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

            player.sendMessage(CC.error("Votre compte §4Discord §cdoit être lié à votre compte §4Minecraft §cpour pouvoir jouer sur le " +
                    "serveur."));
            player.sendMessage(CC.error("Utilisez la commande §4/§clink pour recevoir votre code de vérification à mettre sur Discord."));
            player.sendMessage(CC.error("§4⚠ §cÉvitez de montrer le code de vérification à d'autres personnes."));
            player.sendMessage("§8» §fDiscord: §6discord.gg/§eakiramc");

            Title.sendTitle(player, 10, 5 * 20 * 60, 10, "§c§lNON LIÉ", "§4§l⚠ §cUtilisez §4/link §cpour vous lier");
            return;
        }

        if (profile.getTwoFactor().isEnabled()) {
            if (profile.getTwoFactor().getAllowedIp().equals(HashUtils.hash(player.getAddress().getAddress().getHostAddress()))) {
                return;
            }

            player.sendMessage(CC.prefix("Veuillez vous §eauthentifier§f. §7(/2fa auth <code>)"));
            SitUtil.sit(player, true);
            return;
        }

        if (profile.getRanks().isModerator()) {
            player.sendMessage(CC.prefix("Vous n'avez pas activé la 2fa, veuillez l'§eactiver§f. §7(/2fa setup)"));
            player.sendMessage(CC.prefix("Une fois la 2fa activée, vous pourrez vous §eauthentifier§f en utilisant la commande §6/§e2fa " +
                    "auth §7<code>§f."));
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
            event.getPlayer().sendMessage(CC.error("Vous devez vous authentifier avant d'utiliser cette commande."));
        }
    }
}
