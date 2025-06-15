package fr.akiramc.bukkit.player.sensitivity;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SensitivityAnalyzer implements PacketListener {
    private final BukkitEngine bukkitEngine;
    private final Map<UUID, PlayerRotationData> playerDataMap = new ConcurrentHashMap<>();
    private static final float EPSILON = 0.0001F;

    public SensitivityAnalyzer(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        // Register cleanup for player quit events
        bukkitEngine.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), bukkitEngine.getPlugin());

        // Process samples every 40 ticks (2 seconds)
        Bukkit.getScheduler().runTaskTimer(bukkitEngine.getPlugin(), this::processSamples, 40, 40);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_ROTATION &&
                event.getPacketType() != PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null) return;

        UUID playerId = player.getUniqueId();
        PlayerRotationData data = playerDataMap.computeIfAbsent(playerId, k -> new PlayerRotationData());

        float currentPitch = getPitchFromPacket(event);
        if (Float.isNaN(data.lastPitch)) {
            data.lastPitch = currentPitch;
            return;
        }

        float delta = Math.abs(currentPitch - data.lastPitch);
        data.lastPitch = currentPitch;

        // Skip if delta is too small
        if (delta < EPSILON) return;

        if (data.lastDelta != 0) {
            float gcd = getGcd(data.lastDelta, delta);
            if (gcd > EPSILON) {
                float f = (float) Math.cbrt(gcd / 1.2F);
                if (f > 0.2F) { // Valid sensitivity range check
                    float sensitivityFactor = (f - 0.2F) / 0.6F;
                    int gameSensitivity = Math.min(200, Math.max(0, (int) (sensitivityFactor * 200)));
                    data.samples.add(gameSensitivity);
                }
            }
        }

        // Update lastDelta for next calculation
        data.lastDelta = delta;
    }

    private float getPitchFromPacket(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_ROTATION) {
            return new WrapperPlayClientPlayerRotation(event).getPitch();
        } else {
            return new WrapperPlayClientPlayerPositionAndRotation(event).getPitch();
        }
    }

    private float getGcd(float a, float b) {
        if (a < b) return getGcd(b, a);
        if (b < EPSILON) return a;
        return getGcd(b, a % b);
    }

    private int computeMode(List<Integer> samples) {
        if (samples.isEmpty()) return -1;

        Map<Integer, Integer> frequencyMap = new HashMap<>();
        for (int value : samples) {
            frequencyMap.put(value, frequencyMap.getOrDefault(value, 0) + 1);
        }

        int mode = -1;
        int maxCount = 0;
        for (Map.Entry<Integer, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mode = entry.getKey();
            }
        }
        return mode;
    }

    private void processSamples() {
        for (Map.Entry<UUID, PlayerRotationData> entry : playerDataMap.entrySet()) {
            UUID playerId = entry.getKey();
            PlayerRotationData data = entry.getValue();

            if (data.samples.isEmpty()) continue;

            int mode = computeMode(data.samples);
            if (mode != -1) {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null && player.isOnline()) {
                    setSensitivity(player, mode);
                }
            }
            data.samples.clear();
        }
    }

    private void setSensitivity(Player player, int value) {
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        bukkitPlayer.setSensitivity(value);
    }

    private static class PlayerRotationData {
        float lastPitch = Float.NaN;
        float lastDelta = 0;
        List<Integer> samples = new ArrayList<>();
    }

    private class PlayerQuitListener implements Listener {
        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            playerDataMap.remove(event.getPlayer().getUniqueId());
        }
    }
}