package fr.rhodless.bukkit.listener;

import com.mongodb.client.model.Filters;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.player.BukkitPlayer;
import fr.rhodless.bukkit.player.PlayerHandler;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.mongo.collections.ProfileCollection;
import fr.rhodless.shared.profile.ClientProfile;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.profile.ProfileHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class ProfileListener implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        String name = player.getName();

        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.hasProfile(player.getUniqueId()).whenLoaded(exists -> {
            if (exists) {
                profileHandler.loadProfile(uuid).whenLoaded(profile -> {
                    profileHandler.getProfiles().add(profile);

                    bukkitEngine.getLogger().info("Loaded profile " + name + " with success.");
                });
            } else {
                ClientProfile profile = new ClientProfile(uuid, name);

                profileHandler.saveProfile(profile);
                ((ClientProfileHandler) profileHandler).getCacheProfiles().put(profile.getUniqueId(), profile);

                bukkitEngine.getLogger().info("Created profile for " + name + " with unique id " + uuid);
            }
        });
    }

    /*@EventHandler
    public void onLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        ProfileHandler profileHandler = API.getProfileHandler();
        boolean profileLoaded = profileHandler.getProfiles().stream()
                .anyMatch(profile -> profile.getUniqueId().equals(player.getUniqueId()));

        if (!profileLoaded) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cUne erreur est survenue lors du chargement de votre profile...");
        }
    }*/

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        bukkitEngine.getScoreboardHandler().onPlayerJoin(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        ProfileHandler profileHandler = API.getProfileHandler();
        Profile profile = profileHandler.getProfile(player.getUniqueId());

        profileHandler.saveProfile(profile);
        profileHandler.getProfiles().remove(profile);

        // Unregister bukkit player
        PlayerHandler playerHandler = bukkitEngine.getPlayerHandler();
        BukkitPlayer bukkitPlayer = playerHandler.getPlayer(player);

        playerHandler.unregisterPlayer(player);
        bukkitPlayer.getPlayerScoreboard().deleteScoreboard(bukkitPlayer, player);
    }
}
