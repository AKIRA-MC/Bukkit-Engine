package fr.akiramc.bukkit.server.errata.listener;

import ac.errata.api.ErrataUser;
import ac.errata.api.check.ErrataCheck;
import ac.errata.api.event.DetectionEvent;
import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.errata.ErrataBukkitHandler;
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
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;

@RequiredArgsConstructor
public class ErrataBukkitListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final ErrataBukkitHandler bukkitHandler;

    @EventHandler
    public void onAlert(DetectionEvent event) {
        ErrataUser errataUser = event.getPlayer();
        ErrataCheck errataCheck = event.getCheck();

        WrapperErrataUser wrapperErrataUser = getWrappedUser(errataUser);
        WrapperErrataCheck wrapperErrataCheck = getWrappedCheck(errataCheck);
        WrapperErrataAlert errataAlert = new WrapperErrataAlert(wrapperErrataUser, wrapperErrataCheck, event.getDetails(), event.getViolations(),
                event.getAddedViolations());

        Player player = errataUser.getBukkitPlayer();
        ErrataHandler errataHandler = bukkitEngine.getClientAPI().getErrataHandler();
        bukkitEngine.getExecutorService().execute(() -> {
            boolean hasProfile = errataHandler.hasProfile(errataUser.getUniqueId());
            ErrataProfile profile = !hasProfile ? new ErrataProfile(player.getUniqueId()) : errataHandler.loadProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), errataAlert);
            errataHandler.saveProfile(profile);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                if (profile1.getRanks().hasPermission(RankWeight.RESP)) {
                    onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(errataAlert, wrapperErrataCheck, wrapperErrataUser, player.getName()));
                }
            }
        });
    }

    private WrapperErrataUser getWrappedUser(ErrataUser errataUser) {
        Player player = errataUser.getBukkitPlayer();

        Vector3d position = new Vector3d(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ());
        return new WrapperErrataUser(player.getUniqueId(), errataUser.getClientBrand(), errataUser.getCurrentClicksPerSecond(),
                errataUser.getHighestClicksPerSecond(), errataUser.getPing(), errataUser.getAveragePing(), errataUser.getVersionId(),
                errataUser.getVersionName(), player.getGameMode().name(), player.isFlying(), position, player.getWorld().getName(), player.getTicksLived());
    }

    private WrapperErrataCheck getWrappedCheck(ErrataCheck errataCheck) {
        return new WrapperErrataCheck(errataCheck.getFriendlyName(), errataCheck.getIdentifier(), errataCheck.getName(),
                errataCheck.getPunishThreshold(), errataCheck.getType().name(), errataCheck.getViolations(), System.currentTimeMillis());
    }
}
