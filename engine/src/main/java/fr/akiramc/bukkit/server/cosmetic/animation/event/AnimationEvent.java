package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimIdentifiable;

public interface AnimationEvent extends AnimIdentifiable {

    static AnimationEvent create(String id) {
        return new CustomAnimationEvent(id);
    }

}
