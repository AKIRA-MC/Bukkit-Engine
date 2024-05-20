package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.particle.ReflectionUtils;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.disguise.BukkitDisguisePacket;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class BukkitDisguiseListener implements PacketListener {
    private final BukkitEngine bukkitEngine;

    @SneakyThrows
    @IncomingPacketHandler
    public void onReceive(BukkitDisguisePacket packet) {
        UUID uniqueId = packet.getUniqueId();

        Player player = bukkitEngine.getServer().getPlayer(uniqueId);
        if (player == null) {
            return;
        }

        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        ProfileDisguise profileDisguise = packet.getDisguise();

        GameProfile gameProfile = ((CraftPlayer) player).getHandle().getProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", packet.getDisguise().isDisguised() ? profileDisguise.getName() : profile.getName());

        for (Player target : Bukkit.getOnlinePlayers()) {
            target.hidePlayer(player);
        }

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
            Bukkit.getOnlinePlayers().forEach(target -> {
                WrapperPlayServerPlayerInfo.PlayerData playerData1 = new WrapperPlayServerPlayerInfo.PlayerData(null,
                        new UserProfile(packet.getOldUniqueId(), profileDisguise.getName()), GameMode.SURVIVAL, 10);
                WrapperPlayServerPlayerInfo.PlayerData playerData2 = new WrapperPlayServerPlayerInfo.PlayerData(null,
                        new UserProfile(profileDisguise.getUniqueId(), profileDisguise.getName()), GameMode.SURVIVAL, 10);
                WrapperPlayServerPlayerInfo.PlayerData playerData3 = new WrapperPlayServerPlayerInfo.PlayerData(null,
                        new UserProfile(profile.getUniqueId(), profile.getName()), GameMode.SURVIVAL, 10);
                WrapperPlayServerPlayerInfo removePacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER,
                        playerData1, playerData2, playerData3);
                playerManager.sendPacket(target, removePacket);

                target.showPlayer(player);
            });

            List<TextureProperty> properties = List.of(new TextureProperty("textures", profileDisguise.getTextureValue(), profileDisguise.getTextureSignature()));
            WrapperPlayServerPlayerInfo.PlayerData addData = new WrapperPlayServerPlayerInfo.PlayerData(null,
                    new UserProfile(profileDisguise.getUniqueId(), profileDisguise.getName(), properties), GameMode.SURVIVAL, 10);
            WrapperPlayServerPlayerInfo addPacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, addData);
            playerManager.sendPacket(player, addPacket);
        }, 1L);
    }
}
