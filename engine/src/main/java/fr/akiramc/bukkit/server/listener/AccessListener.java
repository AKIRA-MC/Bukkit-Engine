package fr.akiramc.bukkit.server.listener;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.menu.settings.LanguageMenu;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;

@RequiredArgsConstructor
public class AccessListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final ClientAPI api;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) {
            return;
        }

        /*if (profile.getDiscordId() == null) {
            SitUtil.sit(player, true);

            player.sendMessage(CC.translate(player, "link"));
            Title.sendTitle(player, 10, 100 * 20 * 60, 10, CC.translate(player, "link_title"), CC.translate(player, "link_subtitle"));
            return;
        }*/

        if (!profile.isChoseLang()) {
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
                BukkitAPI.getMenuHandler().openMenu(player, new LanguageMenu(bukkitEngine, null));
            }, 20);
        }

        if (profile.getTwoFactor().isEnabled()) {
            if (api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), player.getAddress().getAddress().getHostAddress())) {
                return;
            }

            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "twofa_warning"));
            SitUtil.sit(player, true);
            return;
        }

        if (profile.getRanks().isModerator()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "twofa_warning_not_setup"));
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "twofa_warning_not_setup_two"));
            SitUtil.sit(player, true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        String playerAddress = player.getAddress().getAddress().getHostAddress();
        if (/*profile.getDiscordId() == null || */!api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress)) {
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
        /*if (profile.getDiscordId() == null) {
            event.setCancelled(true);
            return;
        }*/

        if (!api.getTwoFactorHandler().isAuthenticated(player.getUniqueId(), playerAddress)
                && !this.isCommandAllowed(event.getMessage().replace("/", ""))) {
            event.setCancelled(true);
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "twofa_warning"));
        }
    }
}
