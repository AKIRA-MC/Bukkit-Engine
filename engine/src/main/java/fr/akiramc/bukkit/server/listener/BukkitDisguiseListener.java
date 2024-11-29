package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.mojang.authlib.GameProfile;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.particle.ReflectionUtils;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.impl.disguise.DefaultPlayerDisguiseListener;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo.Action;
import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo.PlayerData;

public class BukkitDisguiseListener extends DefaultPlayerDisguiseListener {
    private final BukkitEngine bukkitEngine;

    public BukkitDisguiseListener(BukkitEngine bukkitEngine, ClientProfileHandler profileHandler) {
        super(profileHandler);
        this.bukkitEngine = bukkitEngine;
    }

    @SneakyThrows
    @IncomingPacketHandler
    public void onReceive(PlayerDisguisePacket packet) {
        super.onReceive(packet);

        UUID uniqueId = packet.getPlayerId();
        Player player = bukkitEngine.getServer().getPlayer(uniqueId);
        if (player == null) {
            return;
        }

        ProfileDisguise disguise = packet.getProfileDisguise();
        GameProfile gameProfile = ((CraftPlayer) player).getHandle().getProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", disguise.getName());

        for (Player target : Bukkit.getOnlinePlayers()) {
            target.hidePlayer(player);
        }

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
            for (Player target : Bukkit.getOnlinePlayers()) {
                UUID newId = packet.getProfileDisguise().getUniqueId();
                PlayerData playerData1 = new PlayerData(null, new UserProfile(packet.getOldUniqueId(), packet.getName()), GameMode.SURVIVAL, 10);
                PlayerData playerData2 = new PlayerData(null, new UserProfile(newId, packet.getName()), GameMode.SURVIVAL, 10);
                PlayerData playerData3 = new PlayerData(null, new UserProfile(packet.getPlayerId(), packet.getName()), GameMode.SURVIVAL, 10);
                WrapperPlayServerPlayerInfo removePacket = new WrapperPlayServerPlayerInfo(Action.REMOVE_PLAYER, playerData1, playerData2, playerData3);
                playerManager.sendPacket(target, removePacket);

                target.showPlayer(player);
            }

            if (!packet.isDisconnect()) {
                List<TextureProperty> properties = List.of(new TextureProperty("textures", disguise.getTextureValue(), disguise.getTextureSignature()));
                UserProfile userProfile = new UserProfile(disguise.getUniqueId(), disguise.getName(), properties);
                PlayerData addData = new PlayerData(null, userProfile, GameMode.SURVIVAL, 10);
                WrapperPlayServerPlayerInfo addPacket = new WrapperPlayServerPlayerInfo(Action.ADD_PLAYER, addData);
                playerManager.sendPacket(player, addPacket);
            }
        }, 1L);
    }
}
