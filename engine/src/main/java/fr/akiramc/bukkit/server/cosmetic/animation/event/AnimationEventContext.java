package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimIdentifiable;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationPlayer;
import org.bukkit.Location;

public record AnimationEventContext(AnimationPlayer player, AnimationHolder holder, Location center, AnimIdentifiable hook) {

    public boolean isIndepedant() {
        return this.holder() == null || this.hook() == null;
    }

}
