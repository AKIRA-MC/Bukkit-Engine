package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo.PlayerData;

@RequiredArgsConstructor
public class DisguiseListener extends PacketListenerAbstract implements Listener {
    private final BukkitEngine bukkitEngine;

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        ProfileDisguise profileDisguise = profile.getDisguise();

        if (profileDisguise.isDisguised() || profileDisguise.getUniqueId() != null) {
            UserProfile userProfile = new UserProfile(profileDisguise.getUniqueId(), profileDisguise.getName());
            PlayerData playerData = new PlayerData(null, userProfile, GameMode.SURVIVAL, 10);
            WrapperPlayServerPlayerInfo packet = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, playerData);

            Bukkit.getScheduler().runTaskLater(bukkitEngine, () ->
                    Bukkit.getOnlinePlayers().forEach(target -> NMS.getPlayerAccess().sendPacket(target, packet)), 1);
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
            Object clonedBytes = event.getFullBufferClone();
            int entityId = ByteBufHelper.readVarInt(clonedBytes);
            UUID uniqueId = new UUID(ByteBufHelper.readLong(clonedBytes), ByteBufHelper.readLong(clonedBytes));

            Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(uniqueId);
            if (profile == null) {
                return;
            }
            ProfileDisguise profileDisguise = profile.getDisguise();

            if (!player.getUniqueId().equals(uniqueId) && profileDisguise.isDisguised()) {
                WrapperPlayServerSpawnPlayer packet = new WrapperPlayServerSpawnPlayer(event);
                packet.setUUID(profileDisguise.getUniqueId());
            }
        }

        if (packetType == PacketType.Play.Server.PLAYER_INFO) {
            WrapperPlayServerPlayerInfo packet = new WrapperPlayServerPlayerInfo(event);
            for (WrapperPlayServerPlayerInfo.PlayerData playerData : packet.getPlayerDataList()) {
                UserProfile userProfile = playerData.getUserProfile();
                if (userProfile == null || packet.getAction() == WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER) {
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
