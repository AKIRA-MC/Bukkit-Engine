package fr.akiramc.bukkit.server.errata.listener;

import ac.errata.api.ErrataUser;
import ac.errata.api.check.CheckType;
import ac.errata.api.check.ErrataCheck;
import ac.errata.api.event.DetectionEvent;
import ac.errata.api.event.MitigationEvent;
import ac.errata.api.event.PunishEvent;
import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.server.errata.ErrataBukkitHandler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.shared.errata.ErrataHandler;
import fr.akiramc.shared.errata.ErrataProfile;
import fr.akiramc.shared.errata.alert.WrapperErrataAlert;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataCheck;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataUser;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class ErrataBukkitListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final ErrataBukkitHandler bukkitHandler;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onStunAlert(DetectionEvent event) {
        ErrataUser errataUser = event.getPlayer();
        Player player = errataUser.getBukkitPlayer();
        long lastSit = SitUtil.LAST_SIT.getOrDefault(player.getUniqueId(), 0L);
        if (SitUtil.ENTITY_IDS.containsKey(player.getUniqueId()) || System.currentTimeMillis() - lastSit < 2_000) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onStunMitigation(MitigationEvent event) {
        ErrataUser errataUser = event.getPlayer();
        Player player = errataUser.getBukkitPlayer();
        long lastSit = SitUtil.LAST_SIT.getOrDefault(player.getUniqueId(), 0L);
        if (SitUtil.ENTITY_IDS.containsKey(player.getUniqueId()) || System.currentTimeMillis() - lastSit < 2_000) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPunish(PunishEvent event) {
        ErrataUser errataUser = event.getPlayer();
        Player player = errataUser.getBukkitPlayer();
        long lastSit = SitUtil.LAST_SIT.getOrDefault(player.getUniqueId(), 0L);
        if (SitUtil.ENTITY_IDS.containsKey(player.getUniqueId()) || System.currentTimeMillis() - lastSit < 2_000) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onAlert(DetectionEvent event) {
        ErrataUser errataUser = event.getPlayer();
        ErrataCheck errataCheck = event.getCheck();

        WrapperErrataUser wrapperErrataUser = getWrappedUser(errataUser);
        WrapperErrataCheck wrapperErrataCheck = getWrappedCheck(errataCheck);
        WrapperErrataAlert errataAlert = new WrapperErrataAlert(wrapperErrataUser, wrapperErrataCheck, event.getDetails(), event.getViolations(),
                event.getAddedViolations());

        bukkitHandler.getLatestViolations().put(errataUser.getUniqueId(), System.currentTimeMillis());
        Map<UUID, Double> currentViolations = bukkitHandler.getCurrentViolations();
        currentViolations.put(errataUser.getUniqueId(), currentViolations.getOrDefault(errataUser.getUniqueId(), 0.0) + event.getAddedViolations());

        Player player = errataUser.getBukkitPlayer();
        ErrataHandler errataHandler = bukkitEngine.getClientAPI().getErrataHandler();
        bukkitEngine.getExecutorService().execute(() -> {
            boolean hasProfile = errataHandler.hasProfile(errataUser.getUniqueId());
            ErrataProfile profile = !hasProfile ? new ErrataProfile(player.getUniqueId()) : errataHandler.loadProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), errataAlert);
            errataHandler.saveProfile(profile);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                if (profile1.getRanks().hasPermission(RankWeight.RESP) && profile1.getStaff().isAlerts()) {
                    onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(null, errataAlert, wrapperErrataCheck, wrapperErrataUser, player.getName()));
                }
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        SitUtil.ENTITY_IDS.remove(player.getUniqueId());
        SitUtil.LAST_SIT.remove(player.getUniqueId());
    }

    private WrapperErrataUser getWrappedUser(ErrataUser errataUser) {
        Player player = errataUser.getBukkitPlayer();
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);

        Vector3d position = new Vector3d(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ());
        return new WrapperErrataUser(player.getUniqueId(), errataUser.getClientBrand(), bukkitPlayer.getLatestMaxClicksPerSecond(),
                bukkitPlayer.getMaxClicksPerSecond(), errataUser.getPing(), errataUser.getAveragePing(), errataUser.getVersionId(),
                errataUser.getVersionName(), player.getGameMode().name(), player.isFlying(), position, player.getWorld().getName(), player.getTicksLived());
    }

    private WrapperErrataCheck getWrappedCheck(ErrataCheck errataCheck) {
        return new WrapperErrataCheck(errataCheck.getFriendlyName(), errataCheck.getIdentifier(), errataCheck.getName(),
                errataCheck.getPunishThreshold(), errataCheck.getType().name(), errataCheck.getViolations(), System.currentTimeMillis());
    }
}
