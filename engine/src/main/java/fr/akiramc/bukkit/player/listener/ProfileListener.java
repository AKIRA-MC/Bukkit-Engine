package fr.akiramc.bukkit.player.listener;

import com.mojang.authlib.properties.Property;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.bossbar.internal.WitherBossBar;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.player.EnginePlayerHandler;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.screenshare.ScreenShare;
import fr.akiramc.shared.screenshare.ScreenShareHandler;
import fr.akiramc.shared.screenshare.ScreenSharePriority;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.UUID;

@RequiredArgsConstructor
public class ProfileListener implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();

        ClientProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();
        ClientProfile profile = profileHandler.loadProfile(uuid);
        profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);
        ClientGuildHandler guildHandler = bukkitEngine.getClientAPI().getGuildHandler();
        if (profile.getGuildId() != null) {
            if (guildHandler.getLoadedGuilds().stream().noneMatch(guild -> guild.getId().equals(profile.getGuildId()))) {
                Guild guild = guildHandler.loadGuildSync(profile.getGuildId());
                if (guild == null) {
                    profile.setGuildId(null);
                    profileHandler.saveProfile(profile);
                    return;
                }

                guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void cancelLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();
        boolean profileLoaded = profileHandler.getOnlineProfilesMap().containsKey(player.getUniqueId());

        if (!profileLoaded) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cAn internal error occurred while loading your profile. Please try again.");
            return;
        }

        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        Collection<Property> properties = ((CraftPlayer) player).getHandle().getProfile().getProperties().get("textures");
        if (properties == null || properties.isEmpty()) {
            return;
        }

        Property property = properties.iterator().next();
        String value = property.getValue();
        String signature = property.getSignature();
        if (profile.getTextureSignature() == null || profile.getTextureValue() == null ||
                !value.equals(profile.getTextureValue()) || !signature.equals(profile.getTextureSignature())) {
            profile.setTextureValue(value);
            profile.setTextureSignature(signature);
            profileHandler.saveProfile(profile);
            profileHandler.getNameToTextureCache().put(profile.getName().toLowerCase(), value);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        bukkitEngine.getScoreboardHandler().onPlayerJoin(player);

        ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
        if (screenShareHandler.getScreenShare(player.getUniqueId()) != null) {
            ScreenShare screenShare = screenShareHandler.getScreenShare(player.getUniqueId());
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                if (profile.getRanks().getActiveGrants().stream().anyMatch(grant -> grant.getRank().getWeight() == 27)) {
                    ChatColor color = screenShare.getPriority() == ScreenSharePriority.HIGH ? ChatColor.RED : screenShare.getPriority() == ScreenSharePriority.LOW ? ChatColor.GREEN : ChatColor.YELLOW;
                    onlinePlayer.sendMessage(CC.translate("", onlinePlayer, "screenshare_joined", color + player.getName()));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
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
                bukkitEngine.getClientAPI().getGuildHandler().getLoadedGuildsMap().remove(guild.getId());
            }
        }

        for (WitherBossBar internalBossBar : bukkitPlayer.getInternalBossBars()) {
            internalBossBar.getParentBossBar().removePlayer(player);
        }

        playerHandler.unregisterPlayer(player);
        bukkitPlayer.getPlayerScoreboard().deleteScoreboard(bukkitPlayer, player);
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        if (event.getTicks() % 2 == 0) {
            World world = Bukkit.getWorlds().get(0);

            Sidebar sidebar = bukkitEngine.getScoreboardHandler().getSidebar(world);
            sidebar.update();
        }
    }
}
