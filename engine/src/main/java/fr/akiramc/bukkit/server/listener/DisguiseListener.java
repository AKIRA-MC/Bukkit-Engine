package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoRemove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.particle.ReflectionUtils;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class DisguiseListener extends PacketListenerAbstract implements Listener {
    private final BukkitEngine bukkitEngine;

    @SneakyThrows
    @EventHandler(priority = EventPriority.LOW)
    public void onLogin(PlayerLoginEvent event) {
        CraftPlayer player = (CraftPlayer) event.getPlayer();
        GameProfile gameProfile = player.getHandle().getProfile();
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        ProfileDisguise profileDisguise = profile.getDisguise();

        if (profileDisguise.isDisguiseOnUpdate() && !profileDisguise.isDisguised()) {
            profileDisguise.setDisguiseOnUpdate(false);
            profileDisguise.setDisguised(true);
            API.getProfileHandler().saveProfile(profile);
        } else if (profileDisguise.isDisguiseOnUpdate() && profileDisguise.isDisguised()) {
            profileDisguise.setDisguiseOnUpdate(false);
            profileDisguise.setDisguised(false);
            API.getProfileHandler().saveProfile(profile);
        }

        if (profileDisguise.isDisguised()) {
            ReflectionUtils.setValue(gameProfile, true, "name", profileDisguise.getName());

            gameProfile.getProperties().removeAll("textures");
            gameProfile.getProperties().put("textures", new Property("textures", profileDisguise.getTextureValue(),
                    profileDisguise.getTextureSignature()));
        } else if (!gameProfile.getName().equals(profileDisguise.getName())) {
            ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());

            gameProfile.getProperties().removeAll("textures");
            gameProfile.getProperties().put("textures", new Property("textures", profile.getTextureValue(),
                    profile.getTextureSignature()));
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        ProfileDisguise profileDisguise = profile.getDisguise();

        if (profileDisguise.isDisguised()) {
            WrapperPlayServerPlayerInfoRemove packet = new WrapperPlayServerPlayerInfoRemove(player.getUniqueId(), profileDisguise.getUniqueId());

            Bukkit.getOnlinePlayers().forEach(target -> {
                NMS.getPlayerAccess().sendPacket(target, packet);
                target.hidePlayer(player);
            });
            Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> Bukkit.getOnlinePlayers().forEach(target -> {
                NMS.getPlayerAccess().sendPacket(target, packet);
                target.hidePlayer(player);
            }), 1);
        }
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        PacketTypeCommon packetType = event.getPacketType();
        Player player = (Player) event.getPlayer();
        if (player == null) {
            return;
        }

        if (packetType == PacketType.Play.Server.SPAWN_PLAYER) {
            WrapperPlayServerSpawnPlayer packet = new WrapperPlayServerSpawnPlayer(event);
            UUID uniqueId = packet.getUUID();

            Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(uniqueId);
            if (profile == null) {
                return;
            }
            ProfileDisguise profileDisguise = profile.getDisguise();

            if (!player.getUniqueId().equals(uniqueId) && profileDisguise.isDisguised()) {
                packet.setUUID(profileDisguise.getUniqueId());
            }
        }

        if (packetType == PacketType.Play.Server.PLAYER_INFO_UPDATE) {
            WrapperPlayServerPlayerInfoUpdate packet = new WrapperPlayServerPlayerInfoUpdate(event);
            for (WrapperPlayServerPlayerInfoUpdate.PlayerInfo entry : packet.getEntries()) {
                UserProfile userProfile = entry.getGameProfile();
                Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(userProfile.getUUID());
                if (profile == null) {
                    return;
                }
                ProfileDisguise profileDisguise = profile.getDisguise();

                if (profileDisguise.isDisguised()) {
                    if (!player.getUniqueId().equals(userProfile.getUUID())) {
                        userProfile.setUUID(profileDisguise.getUniqueId());
                    }
                    userProfile.setName(profileDisguise.getName());
                    userProfile.getTextureProperties().removeIf(textureProperty -> textureProperty.getName().equals("textures"));
                    userProfile.getTextureProperties().add(new TextureProperty(
                            "textures",
                            profileDisguise.getTextureValue(),
                            profileDisguise.getTextureSignature()
                    ));
                }
            }
        }

        if (packetType == PacketType.Play.Server.PLAYER_INFO_REMOVE) {
            WrapperPlayServerPlayerInfoRemove packet = new WrapperPlayServerPlayerInfoRemove(event);
            for (UUID profileId : packet.getProfileIds()) {
                Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(profileId);
                if (profile == null) {
                    return;
                }
                ProfileDisguise profileDisguise = profile.getDisguise();

                if (profileDisguise.isDisguised()) {
                    List<UUID> profileIds = new ArrayList<>(packet.getProfileIds());
                    profileIds.add(profileDisguise.getUniqueId());
                    packet.setProfileIds(profileIds);
                }
            }
        }

        if (packetType == PacketType.Play.Server.PLAYER_INFO) {
            WrapperPlayServerPlayerInfo packet = new WrapperPlayServerPlayerInfo(event);
            for (WrapperPlayServerPlayerInfo.PlayerData playerData : packet.getPlayerDataList()) {
                UserProfile userProfile = playerData.getUserProfile();
                if (userProfile == null) {
                    return;
                }

                Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(userProfile.getUUID());
                if (profile == null) {
                    return;
                }
                ProfileDisguise profileDisguise = profile.getDisguise();

                if (profileDisguise.isDisguised()) {
                    if (!player.getUniqueId().equals(userProfile.getUUID())) {
                        userProfile.setUUID(profileDisguise.getUniqueId());
                    }
                    userProfile.setName(profileDisguise.getName());
                    userProfile.getTextureProperties().removeIf(textureProperty -> textureProperty.getName().equals("textures"));
                    userProfile.getTextureProperties().add(new TextureProperty(
                            "textures",
                            profileDisguise.getTextureValue(),
                            profileDisguise.getTextureSignature()
                    ));
                }
            }
        }
    }
}
