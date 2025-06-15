package fr.akiramc.bukkit.staff;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.shared.API;
import fr.akiramc.shared.event.Listener;
import fr.akiramc.shared.event.Subscribe;
import fr.akiramc.shared.ip.alt.Alt;
import fr.akiramc.shared.ip.alt.event.AltEvent;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.punishment.event.list.PunishmentAddEvent;
import fr.akiramc.shared.punishment.event.list.PunishmentRemoveEvent;
import fr.akiramc.shared.punishment.event.list.PunishmentUpdateEvent;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
public class PunishmentListener implements Listener {

    private final BukkitEngine bukkitEngine;
    private final EngineStaffHandler staffHandler;

    @Subscribe
    public void onAdd(PunishmentAddEvent event) {
        Punishment punishment = event.getPunishment();
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        BukkitServerData currentServer = serverData instanceof BukkitServerData ? (BukkitServerData) serverData : null;

        if (punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        List<UUID> uuids = new ArrayList<>(List.of(punishment.getPlayer()));
        Profile profile = API.getProfileHandler().loadProfile(punishment.getPlayer());
        AltProfile altProfile = API.getIpHandler().loadAltProfile(punishment.getPlayer());
        if (profile != null) {
            uuids.addAll(altProfile.getAlts().stream().filter(alt -> !alt.isUnlinked()).map(Alt::getTargetId).toList());
        }

        for (UUID uuid : uuids) {
            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(uuid);
            if (bukkitPlayer == null) {
                continue;
            }

            bukkitPlayer.addPunishment(punishment);

            if (punishment.getType() == PunishmentType.BAN) {
                if (currentServer != null && currentServer.getBukkitServerType() == punishment.getServerType()) {
                    Player target = Bukkit.getPlayer(uuid);
                    if (target != null) {
                        Bukkit.getScheduler().runTask(bukkitEngine, () -> target.kickPlayer(staffHandler.getBanComponent(target.getUniqueId(), punishment)));
                    }
                }
            }
        }
    }

    @Subscribe
    public void onRemove(PunishmentRemoveEvent event) {
        Punishment punishment = event.getPunishment();

        for (EngineBukkitPlayer player : bukkitEngine.getPlayerHandler().getPlayers().values()) {
            player.removePunishment(punishment);
        }
    }

    @Subscribe
    public void onUpdate(PunishmentUpdateEvent packet) {
        Punishment punishment = packet.getPunishment();

        if (punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        for (EngineBukkitPlayer player : bukkitEngine.getPlayerHandler().getPlayers().values()) {
            player.updatePunishment(punishment);
        }
    }

    @Subscribe
    public void onRemoveAlt(AltEvent event) {
        AltEvent.Result result = event.getResult();
        Set<UUID> uuids = Set.of(event.getUniqueId(), event.getAltUniqueId());

        for (UUID uuid : uuids) {
            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(uuid);
            if (bukkitPlayer == null) {
                continue;
            }

            if (result == AltEvent.Result.REMOVE) {
                bukkitPlayer.removeAltPunishment(uuids);
                continue;
            }

            if (result == AltEvent.Result.ADD) {
                PunishmentHandler punishmentHandler = API.getPunishmentHandler();
                List<Punishment> punishments = punishmentHandler.getActivePunishmentsWithAlts(uuid);

                for (Punishment punishment : punishments) {
                    if (punishment.getType() != PunishmentType.BAN && punishment.getType() != PunishmentType.MUTE) {
                        continue;
                    }

                    bukkitPlayer.addPunishment(punishment);
                }
            }
        }
    }
}
