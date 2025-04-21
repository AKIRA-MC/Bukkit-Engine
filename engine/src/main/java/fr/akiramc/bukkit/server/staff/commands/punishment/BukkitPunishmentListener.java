package fr.akiramc.bukkit.server.staff.commands.punishment;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.server.staff.StaffHandler;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.Alt;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltAddPacket;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltRemovePacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.punishment.protocol.*;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class BukkitPunishmentListener implements PacketListener {

    private final BukkitEngine bukkitEngine;
    private final StaffHandler staffHandler;

    @IncomingPacketHandler
    public void onAdd(PunishmentAddPacket packet) {
        Punishment punishment = packet.getPunishment();
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        BukkitServerData currentServer = serverData instanceof BukkitServerData ? (BukkitServerData) serverData : null;

        if(punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        List<UUID> uuids = new ArrayList<>(List.of(punishment.getPlayer()));
        Profile profile = API.getProfileHandler().loadProfile(punishment.getPlayer());
        if (profile != null) {
            uuids.addAll(profile.getAlts().getAlts().stream().map(Alt::getUniqueId).toList());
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

    @IncomingPacketHandler
    public void onRemove(PunishmentRemovePacket packet) {
        Punishment punishment = packet.getPunishment();

        for (EngineBukkitPlayer player : bukkitEngine.getPlayerHandler().getPlayers().values()) {
            player.removePunishment(punishment);
        }
    }

    @IncomingPacketHandler
    public void onUpdate(PunishmentUpdatePacket packet) {
        Punishment punishment = packet.getPunishment();

        if (punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        for (EngineBukkitPlayer player : bukkitEngine.getPlayerHandler().getPlayers().values()) {
            player.updatePunishment(punishment);
        }
    }

    @IncomingPacketHandler
    public void onRemoveAlt(ProfileAltRemovePacket packet) {
        List<UUID> uuids = new ArrayList<>(List.of(packet.getUniqueId(), packet.getAltUniqueId()));

        for (UUID uuid : uuids) {
            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(uuid);
            if (bukkitPlayer == null) {
                continue;
            }

            bukkitPlayer.removeAltPunishment(uuid);
        }
    }

    @IncomingPacketHandler
    public void onAddAlt(ProfileAltAddPacket packet) {
        List<UUID> uuids = new ArrayList<>(List.of(packet.getUniqueId(), packet.getAltUniqueId()));

        for (UUID uuid : uuids) {
            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(uuid);
            if (bukkitPlayer == null) {
                continue;
            }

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
