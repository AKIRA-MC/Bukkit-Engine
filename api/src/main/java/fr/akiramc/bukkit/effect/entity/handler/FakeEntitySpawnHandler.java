package fr.akiramc.bukkit.effect.entity.handler;

import com.github.retrooper.packetevents.protocol.player.UserProfile;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

public abstract class FakeEntitySpawnHandler {
    public abstract void onSpawn(FakeEntity entity, Player viewer);

    public UserProfile getUserProfile(FakeEntity entity, Player viewer, UserProfile profile) {
        return profile;
    }
}
