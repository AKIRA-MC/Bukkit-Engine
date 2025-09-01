package fr.akiramc.bukkit.server.polar.listener;

import com.github.retrooper.packetevents.util.Vector3d;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.server.polar.PolarBukkitHandler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.polar.PolarHandler;
import fr.akiramc.shared.polar.PolarProfile;
import fr.akiramc.shared.polar.alert.WrapperPolarAlert;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarCheck;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarUser;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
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
import top.polar.api.user.event.type.CloudCheckType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class PolarBukkitListener implements Listener {
    private final BukkitEngine bukkitEngine;
    private final PolarBukkitHandler bukkitHandler;

    private final Map<Player, Map<CheckType, Double>> violationLevels = new HashMap<>();
    private final Map<Player, Map<CheckType, Long>> tresholds = new HashMap<>();

    public void onMitigation(MitigationEvent event) {
        User user = event.user();
        Player player = user.bukkitPlayer().get();
        long lastSit = SitUtil.LAST_SIT.getOrDefault(player.getUniqueId(), 0L);
        CheckType checkType = event.check().type();
        event.cancelled(true);
        if (checkType == CheckType.LATENCY_ABUSE || checkType == CheckType.BLOCK_INTERACT || checkType == CheckType.OCCLUDED_INTERACT ||
                checkType == CheckType.PHASE || checkType == CheckType.GROUND_SPOOF) {
            return;
        }

        if ((SitUtil.ENTITY_IDS.containsKey(player.getUniqueId()) || System.currentTimeMillis() - lastSit < 800) &&
                (checkType == CheckType.MOVEMENT || checkType == CheckType.GROUND_SPOOF || checkType == CheckType.VELOCITY)) {
            return;
        }

        if (player.getGameMode() == GameMode.SPECTATOR && checkType == CheckType.MOVEMENT) {
            return;
        }

        if (event.check().type() != CheckType.REACH && event.check().type() != CheckType.TICK_SPEED) {
            Map<CheckType, Double> levels = violationLevels.computeIfAbsent(player, _ -> new HashMap<>());
            levels.put(checkType, levels.getOrDefault(checkType, 0.0) + 0.99999);

            Map<CheckType, Long> tresholds = this.tresholds.computeIfAbsent(player, _ -> new HashMap<>());
            if (tresholds.getOrDefault(checkType, 0L) > System.currentTimeMillis() - 300) {
                return;
            }

            tresholds.put(checkType, System.currentTimeMillis());

            onAlert(DetectionAlertEvent.builder().user(user).details(event.details()).check(event.check()).build(), levels.get(checkType));
        }
    }

    public void onAlert(DetectionAlertEvent event) {
        onAlert(event, -1);
    }

    public void onAlert(DetectionAlertEvent event, double vl) {
        User user = event.user();
        Player player = user.bukkitPlayer().get();

        WrapperPolarUser wrapperPolarUser = getWrappedUser(user);
        double realVl = vl == -1 ? event.check().violationLevel() : vl;
        WrapperPolarCheck wrapperPolarCheck = getWrappedCheck(event, realVl);
        WrapperPolarAlert alert = new WrapperPolarAlert(wrapperPolarUser, wrapperPolarCheck);

        if (event.check().type() == CheckType.OCCLUDED_INTERACT) {
            return;
        }

        bukkitHandler.getLatestViolations().put(player.getUniqueId(), System.currentTimeMillis());
        Map<UUID, Double> currentViolations = bukkitHandler.getCurrentViolations();

        double totalViolations = currentViolations.getOrDefault(player.getUniqueId(), 0.0) + realVl;
        currentViolations.put(player.getUniqueId(), totalViolations);

        PolarHandler polarHandler = bukkitEngine.getClientAPI().getPolarHandler();
        bukkitEngine.getExecutorService().execute(() -> {
            boolean hasProfile = polarHandler.hasProfile(player.getUniqueId());
            PolarProfile profile = !hasProfile ? new PolarProfile(player.getUniqueId()) : polarHandler.loadProfile(player.getUniqueId());
            Profile apiProfile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), alert);
            polarHandler.saveProfile(profile);

            if (event.check().type() != CheckType.MOVEMENT || totalViolations >= 50) {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                    boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
                    if (rank && profile1.getStaff().isAlerts()) {
                        onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(null, wrapperPolarCheck, wrapperPolarUser, player.getName()));
                    }
                }
            }

            if (event.check().type() == CheckType.REACH && totalViolations >= 7.5) {
                banUser(apiProfile.getName());
            }

            if (event.check().type() == CheckType.TICK_SPEED && totalViolations >= 30) {
                banUser(apiProfile.getName());
            }

            if (event.check().type() == CheckType.KILL_AURA && totalViolations >= 15) {
                banUser(apiProfile.getName());
            }

            if (event.check().type() == CheckType.MOVEMENT && totalViolations >= 300) {
                banUser(apiProfile.getName());
            }
        });
    }

    private void banUser(String name) {
        boolean practice = ClientAPI.getInstance().getServerHandler().getCurrentFirstServerData() instanceof PracticeServerData;

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "ban " + name + " " + (practice ? "practice" : "uhc") + " 60d Automatic Cheat Detection");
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
            Profile apiProfile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
            profile.getViolations().put(System.currentTimeMillis(), alert);
            polarHandler.saveProfile(profile);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
                if (rank && profile1.getStaff().isAlerts()) {
                    onlinePlayer.spigot().sendMessage(bukkitHandler.getCheckComponent(null, wrapperPolarCheck, wrapperPolarUser, player.getName()));
                }
            }

            if ((event.check().type() == CloudCheckType.RIGHT_CPS_LIMIT || event.check().type() == CloudCheckType.CPS_LIMIT) && currentViolations.get(player.getUniqueId()) >= 8) {
                banUser(apiProfile.getName());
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
        String friendlyName = "Cloud " + switch (event.cloudCheckType()) {
            case COMBAT_BEHAVIOR -> "Combat Behavior";
            case INVALID_PROTOCOL -> "Invalid Protocol";
            case SCAFFOLD -> "Scaffold";
            case AUTO_CLICKER -> "Auto Clicker M";
            case CHEST_STEALER -> "Chest Stealer";
            case CPS_LIMIT -> "Auto Clicker A";
            case RIGHT_CPS_LIMIT -> "Auto Clicker B";
            case LATENCY_ABUSE -> "Latency Abuse";
        };

        return new WrapperPolarCheck(friendlyName, event.cloudCheckType().name(), true, 0, 0, System.currentTimeMillis(), event.details());
    }

    private WrapperPolarCheck getWrappedCheck(DetectionAlertEvent event, double vl) {
        Check check = event.check();
        double realVl = vl == -1 ? event.check().violationLevel() : vl;
        return new WrapperPolarCheck(check.name(), check.type().name(), false,
                check.punishVl(), realVl, System.currentTimeMillis(), event.details());
    }

    public void onPunishment(PunishmentEvent punishmentEvent) {
        punishmentEvent.cancelled(true);

        //banUser(punishmentEvent.user().username());
    }
}
