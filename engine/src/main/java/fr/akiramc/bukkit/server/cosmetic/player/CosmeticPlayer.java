package fr.akiramc.bukkit.server.cosmetic.player;

import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.UpdatableCosmetic;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.cosmetic.ProfileCosmetics;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class CosmeticPlayer implements Runnable, CosmeticHolder {

    private final Player player;
    private final Map<CosmeticCategory, Cosmetic<?>> current = new HashMap<>();

    @Setter
    private BukkitTask task;
    private int ticks = 0;

    public CosmeticPlayer(Player player) {
        this.player = player;
    }

    public void edit(BiConsumer<Profile, ProfileCosmetics> consumer) {
        ProfileHandler profileHandler = API.getProfileHandler();
        Profile profile = profileHandler.getProfile(player.getUniqueId());
        ProfileCosmetics cosmetics = profile.getCosmetics();
        consumer.accept(profile, cosmetics);
        profileHandler.saveProfile(profile);
    }

    public ProfileCosmetics getCosmetics() {
        ProfileHandler profileHandler = API.getProfileHandler();
        Profile profile = profileHandler.getProfile(player.getUniqueId());
        return profile.getCosmetics();
    }

    public Player asBukkit() {
        return this.player;
    }

    @Override
    public Location getLocation() {
        return this.player.getLocation();
    }

    @Override
    public Location getEyeLocation() {
        return this.player.getEyeLocation();
    }

    @Override
    public int getEntityId() {
        return this.player.getEntityId();
    }

    @Override
    public void run() {
        this.ticks++;

        for (Cosmetic<?> cosmetic : this.current.values())
            if(cosmetic.isActive() && cosmetic instanceof UpdatableCosmetic updatable)
                updatable.update(this.ticks);

    }

    public Cosmetic<?> getCurrent(CosmeticCategory category) {
        return this.current.get(category);
    }

    public void setCurrent(CosmeticCategory category, Cosmetic<?> cosmetic) {
        if(cosmetic == null)
            this.current.remove(category);
        else
            this.current.put(category, cosmetic);
    }

    public Map<CosmeticCategory, Cosmetic<?>> getCurrent() {
        return Map.copyOf(this.current);
    }

    public void destroy() {
        if (this.task instanceof Task) {
            this.task.cancel();
            this.task = null;
        }
        this.current.clear();
    }

    public record Task(BukkitTask delegate) implements BukkitTask {

        @Override
        public int getTaskId() {
            return delegate.getTaskId();
        }

        @Override
        public Plugin getOwner() {
            return delegate.getOwner();
        }

        @Override
        public boolean isSync() {
            return delegate.isSync();
        }

        @Override
        public void cancel() {
            delegate.cancel();
        }

    }

}
