package fr.akiramc.bukkit.server.errata.listener;

import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.errata.PolarBukkitHandler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.shared.polar.PolarHandler;
import fr.akiramc.shared.polar.PolarProfile;
import fr.akiramc.shared.polar.alert.WrapperPolarAlert;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarCheck;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarUser;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import top.polar.api.check.Check;
import top.polar.api.user.User;
import top.polar.api.user.event.CloudDetectionEvent;
import top.polar.api.user.event.DetectionAlertEvent;
import top.polar.api.user.event.MitigationEvent;
import top.polar.api.user.event.PunishmentEvent;
import top.polar.api.user.event.type.CheckType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class PolarBukkitListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final PolarBukkitHandler bukkitHandler;

    public void onMitigation(MitigationEvent event) {
        User user = event.user();
        Player player = user.bukkitPlayer().get();
        long lastSit = SitUtil.LAST_SIT.getOrDefault(player.getUniqueId(), 0L);
        CheckType checkType = event.check().type();
        if ((SitUtil.ENTITY_IDS.containsKey(player.getUniqueId()) || System.currentTimeMillis() - lastSit < 200) &&
                (checkType == CheckType.MOVEMENT || checkType == CheckType.GROUND_SPOOF || checkType == CheckType.VELOCITY)) {
            event.cancelled(true);
        }

        if (player.getGameMode() == GameMode.SPECTATOR && checkType == CheckType.MOVEMENT) {
            event.cancelled(true);
        }
    }

    public void onAlert(DetectionAlertEvent event) {
        User user = event.user();
        Player player = user.bukkitPlayer().get();

        WrapperPolarUser wrapperPolarUser = getWrappedUser(user);
        WrapperPolarCheck wrapperPolarCheck = getWrappedCheck(event);
        WrapperPolarAlert alert = new WrapperPolarAlert(wrapperPolarUser, wrapperPolarCheck);

        bukkitHandler.getLatestViolations().put(player.getUniqueId(), System.currentTimeMillis());
        Map<UUID, Double> currentViolations = bukkitHandler.getCurrentViolations();

        currentViolations.put(player.getUniqueId(), currentViolations.getOrDefault(player.getUniqueId(), 0.0) + event.check().violationLevel());

        PolarHandler polarHandler = bukkitEngine.getClientAPI().getPolarHandler();
        bukkitEngine.getExecutorService().execute(() -> {
            boolean hasProfile = polarHandler.hasProfile(player.getUniqueId());
            PolarProfile profile = !hasProfile ? new PolarProfile(player.getUniqueId()) : polarHandler.loadProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), alert);
            polarHandler.saveProfile(profile);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
                if (rank && profile1.getStaff().isAlerts()) {
                    onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(null, wrapperPolarCheck, wrapperPolarUser, player.getName()));
                }
            }
        });
    }

    public void onCloudAlert(CloudDetectionEvent event) {
        User user = event.user();
        Player player = user.bukkitPlayer().get();

        WrapperPolarUser wrapperPolarUser = getWrappedUser(user);
        WrapperPolarCheck wrapperPolarCheck = getCheckFromCloud(event);
        WrapperPolarAlert alert = new WrapperPolarAlert(wrapperPolarUser, wrapperPolarCheck);

        if (bukkitHandler.getLatestViolations().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis() - 500) {
            return;
        }

        bukkitHandler.getLatestViolations().put(player.getUniqueId(), System.currentTimeMillis());
        Map<UUID, Double> currentViolations = bukkitHandler.getCurrentViolations();

        currentViolations.put(player.getUniqueId(), currentViolations.getOrDefault(player.getUniqueId(), 0.0) + 3.3);

        PolarHandler polarHandler = bukkitEngine.getClientAPI().getPolarHandler();
        bukkitEngine.getExecutorService().execute(() -> {
            boolean hasProfile = polarHandler.hasProfile(player.getUniqueId());
            PolarProfile profile = !hasProfile ? new PolarProfile(player.getUniqueId()) : polarHandler.loadProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), alert);
            polarHandler.saveProfile(profile);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
                if (rank && profile1.getStaff().isAlerts()) {
                    onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(null, wrapperPolarCheck, wrapperPolarUser, player.getName()));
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

    private WrapperPolarUser getWrappedUser(User user) {
        Player player = user.bukkitPlayer().get();
        Vector3d position = new Vector3d(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ());
        return new WrapperPolarUser(player.getUniqueId(), user.clientVersion().brand(), (int) user.connection().latency(), user.clientVersion().name(),
                player.getGameMode().name(), player.isFlying(), position, player.getWorld().getName(), player.getTicksLived());
    }

    private WrapperPolarCheck getCheckFromCloud(CloudDetectionEvent event) {
        String friendlyName = switch (event.cloudCheckType()) {
            case COMBAT_BEHAVIOR -> "Combat Behavior";
            case INVALID_PROTOCOL -> "Invalid Protocol";
            case SCAFFOLD -> "Scaffold";
            case AUTO_CLICKER -> "Auto Clicker M";
            case CHEST_STEALER -> "Chest Stealer";
            case CPS_LIMIT -> "Auto Clicker A";
            case RIGHT_CPS_LIMIT -> "Auto Clicker B";
        };
        return new WrapperPolarCheck(friendlyName, event.cloudCheckType().name(), true, 0,
                0, System.currentTimeMillis(), event.details());
    }

    private WrapperPolarCheck getWrappedCheck(DetectionAlertEvent event) {
        Check check = event.check();
        return new WrapperPolarCheck(check.name(), check.type().name(), false,
                check.punishVl(), check.violationLevel(), System.currentTimeMillis(), event.details());
    }
}
