package fr.rhodless.bukkit.listener;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.event.ServerTickEvent;
import fr.rhodless.bukkit.player.BukkitPlayer;
import fr.rhodless.bukkit.player.PlayerHandler;
import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.profile.ClientProfile;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileListener implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();
        String name = event.getName();

        ClientProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        ClientProfile profile = profileHandler.loadProfileSync(uuid);
        profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

        bukkitEngine.getLogger().info("Loaded profile " + name + " with unique id " + uuid.toString() + ".");
    }

    @EventHandler
    public void cancelLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();
        boolean profileLoaded = profileHandler.getOnlineProfilesMap().containsKey(player.getUniqueId());

        if (!profileLoaded) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cUne erreur est survenue lors du chargement de votre profile...");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        bukkitEngine.getScoreboardHandler().onPlayerJoin(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        ClientProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();
        Profile profile = profileHandler.getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        profileHandler.getOnlineProfilesMap().remove(profile.getUniqueId());

        // Unregister bukkit player
        PlayerHandler playerHandler = bukkitEngine.getPlayerHandler();
        BukkitPlayer bukkitPlayer = playerHandler.getPlayer(player);

        playerHandler.unregisterPlayer(player);
        bukkitPlayer.getPlayerScoreboard().deleteScoreboard(bukkitPlayer, player);
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        if (event.getTicks() % 2 == 0) {
            World world = Bukkit.getWorlds().get(0);

            Sidebar sidebar = BukkitEngine.getInstance().getScoreboardHandler().getSidebar(world);
            sidebar.update();
        }
    }
}
