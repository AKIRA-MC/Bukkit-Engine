package fr.akiramc.bukkit.bossbar.internal;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnLivingEntity;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.mods.impl.ModBossbar;
import com.lunarclient.apollo.module.modsetting.ModSettingModule;
import com.lunarclient.apollo.player.ApolloPlayer;
import com.lunarclient.apollo.player.ApolloPlayerManager;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.bossbar.BossBar;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.util.nms.access.NMS;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class WitherBossBar extends InternalBossBar {
    private final int entityId;
    /*
    Internal
     */
    private Entity entity;
    private Map<Integer, EntityData<?>> dataWatcher = new HashMap<>();

    public WitherBossBar(BukkitEngine bukkitEngine, BossBar parentBossBar, Player player, String text, float progress, boolean visible) {
        super(bukkitEngine, parentBossBar, player, text, progress, parentBossBar.getColor(), null, new HashSet<>(), visible);

        // Create wither
        entity = NMS.getEntityAccess().createEntityInstance(EntityType.WITHER);
        entityId = NMS.getEntityAccess().getNextEntityId();

        // Data watcher
        // ToDo: data watcher per version (1.8/1.9 only supported with these default values)
        // https://wiki.vg/index.php?title=Entity_metadata&oldid=7415#Entity (1.8-1.11)
        setDataWatcher(new EntityData<>(0, EntityDataTypes.BYTE, (byte) 0x20)); // Entity state - invisibility
        setDataWatcher(new EntityData<>(7, EntityDataTypes.INT, 0)); // Potion effect color
        setDataWatcher(new EntityData<>(8, EntityDataTypes.BYTE, (byte) 0)); // Potion effect ambient (boolean)
        setDataWatcher(new EntityData<>(15, EntityDataTypes.BYTE, (byte) 1)); // AI disabled (boolean)
        setDataWatcher(new EntityData<>(20, EntityDataTypes.INT, Integer.MAX_VALUE)); // Invulnerable time
        updateDataWatcher();

        if (visible) {
            sendSpawnPacket();
            updateToPlayer();
        }

        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        bukkitPlayer.getInternalBossBars().add(this);
    }

    /*
    Public methods
     */
    @Override
    public void setText(String text) {
        super.setText(text);
        updateDataWatcher();
    }

    @Override
    public void setProgress(float progress) {
        super.setProgress(progress);
        updateDataWatcher();
    }

    @Override
    public void show() {
        super.show();
        sendSpawnPacket();
        updateToPlayer();
    }

    @Override
    public void hide() {
        super.hide();
        sendDestroyPacket();
    }

    @Override
    public void destroy() {
        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        if (bukkitPlayer != null) {
            bukkitPlayer.getInternalBossBars().remove(this);
        }

        hide();

        entity = null;
        dataWatcher = null;

        super.destroy();
    }

    @Override
    public void updateToPlayer() {
        if (visible) {
            sendMetadataPacket();
            sendTeleportPacket();
            updateApolloColor();
        }
    }

    public void updateApolloColor() {
        if (latestColorSent == null || latestColorSent != color) {
            ApolloPlayerManager playerManager = Apollo.getPlayerManager();
            Optional<ApolloPlayer> apolloPlayerOptional = playerManager.getPlayer(player.getUniqueId());

            if (apolloPlayerOptional.isPresent()) {
                ApolloPlayer apolloPlayer = apolloPlayerOptional.get();
                ModSettingModule modSettingModule = Apollo.getModuleManager().getModule(ModSettingModule.class);

                modSettingModule.getOptions().set(apolloPlayer, ModBossbar.BAR_COLOR, color);
                latestColorSent = color;
            }
        }
    }

    /*
    Private methods
     */
    // Location
    private Location getWitherLocation() {
        Location location = player.getLocation();

        int multiplier = 50;

        if (!player.getGameMode().equals(GameMode.SPECTATOR)) {
            boolean onAir = !player.isOnGround();
            float pitch = location.getPitch();
            if (pitch > 80) {
                multiplier = onAir ? 32 : 16;
            } else if (pitch > 50) {
                multiplier = onAir ? 40 : 30;
            } else if (pitch > 25) {
                multiplier = onAir ? 48 : 35;
            } else if (pitch > 8) {
                multiplier = onAir ? 50 : 40;
            }
        }

        return location.clone().add(location.getDirection().multiply(multiplier));
    }

    // Data watcher
    private void updateDataWatcher() {
        String stringText = getTextForPlayer(player);
        if (stringText.length() > 256) {
            stringText = stringText.substring(0, 255);
        }
        setDataWatcher(new EntityData<>(2, EntityDataTypes.STRING, stringText)); // Name tag
        setDataWatcher(new EntityData<>(6, EntityDataTypes.FLOAT, Math.max(0.01f, progress) * 300.0f)); // Health
    }

    private void setDataWatcher(EntityData<?> value) {
        dataWatcher.put(value.getIndex(), value);
    }

    // Packet methods
    private void sendSpawnPacket() {
        Location location = getWitherLocation();
        WrapperPlayServerSpawnLivingEntity packet = new WrapperPlayServerSpawnLivingEntity(entityId, entity.getUniqueId(),
                EntityTypes.WITHER, new Vector3d(location.getX(),
                location.getY(), location.getZ()), location.getYaw(), location.getPitch(),
                0.0f, new Vector3d(), new ArrayList<>(dataWatcher.values()));
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    private void sendDestroyPacket() {
        WrapperPlayServerDestroyEntities packet = new WrapperPlayServerDestroyEntities(entityId);
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    private void sendMetadataPacket() {
        WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(entityId, new ArrayList<>(dataWatcher.values()));
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    private void sendTeleportPacket() {
        Location location = getWitherLocation();
        WrapperPlayServerEntityTeleport packet = new WrapperPlayServerEntityTeleport(entityId,
                new Vector3d(location.getX(), location.getY(), location.getZ()),
                location.getYaw(), location.getPitch(), false);
        NMS.getPlayerAccess().sendPacket(player, packet);
    }
}
