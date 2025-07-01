package fr.akiramc.bukkit.server.cosmetic.animation.holder;

import org.bukkit.Location;

public interface AnimationHolderFactory {

    AnimationHolder createAnimationHolder(Location location);

    @Deprecated
    static AnimationHolderFactory bukkit() {
        return BukkitAnimationFactory.INSTANCE;
    }

}
