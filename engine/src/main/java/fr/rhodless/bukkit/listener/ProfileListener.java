package fr.rhodless.bukkit.listener;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.bossbar.internal.WitherBossBar;
import fr.rhodless.bukkit.event.ServerTickEvent;
import fr.rhodless.bukkit.player.EngineBukkitPlayer;
import fr.rhodless.bukkit.player.EnginePlayerHandler;
import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.guild.ClientGuildHandler;
import fr.rhodless.shared.guild.Guild;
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


        // load profile
        ClientProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        ClientProfile profile = profileHandler.loadProfile(uuid);
        profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

        // load guild
        ClientGuildHandler guildHandler = bukkitEngine.getClientAPI().getGuildHandler();

        if (profile.getGuildId() != null) {
            if (guildHandler.getLoadedGuilds().stream().noneMatch(guild -> guild.getId().equals(profile.getGuildId()))) {
                guildHandler.loadGuild(profile.getGuildId(), guild -> {
                    if (guild == null) {
                        profile.setGuildId(null);
                        profileHandler.saveProfile(profile);
                        return;
                    }

                    bukkitEngine.getLogger().info("Loaded guild " + guild.getName() + " with unique id " + guild.getId().toString() + ".");
                    guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);
                });
            }
        }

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
        EnginePlayerHandler playerHandler = bukkitEngine.getPlayerHandler();
        EngineBukkitPlayer bukkitPlayer = playerHandler.getPlayer(player);

        Guild guild = profile.getGuild();
        if (guild != null) {
            if (guild.getMembers().stream().filter(member -> !member.getUniqueId().equals(player.getUniqueId()))
                    .noneMatch(member -> Bukkit.getPlayer(member.getUniqueId()) != null)) {
                bukkitEngine.getLogger().info("Unloaded guild " + guild.getName() + " with unique id " + guild.getId().toString() + ".");
                bukkitEngine.getClientAPI().getGuildHandler().getLoadedGuildsMap().remove(guild.getId());
            }
        }

        playerHandler.unregisterPlayer(player);
        bukkitPlayer.getPlayerScoreboard().deleteScoreboard(bukkitPlayer, player);

        for (WitherBossBar internalBossBar : bukkitPlayer.getInternalBossBars()) {
            internalBossBar.getParentBossBar().removePlayer(player);
        }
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
