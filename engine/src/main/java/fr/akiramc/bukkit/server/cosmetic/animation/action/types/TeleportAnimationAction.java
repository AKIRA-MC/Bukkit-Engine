package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class TeleportAnimationAction extends PositionalAnimationAction {

    public static final String TYPE = "teleport";

    public TeleportAnimationAction() {
    }

    public TeleportAnimationAction(String id) {
        super(id);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        if (context.isIndependent()) return;

        AnimationHolder holder = context.holder();
        Location location = this.position(context);

        holder.teleport(location);
    }

    @Override
    public TeleportAnimationAction setId(String id) {
        return (TeleportAnimationAction) super.setId(id);
    }

    @Override
    public TeleportAnimationAction setRelativeAs(boolean relativeAs) {
        return (TeleportAnimationAction) super.setRelativeAs(relativeAs);
    }

    @Override
    public TeleportAnimationAction setDistance(ArmorStandPosition position, double dist) {
        return (TeleportAnimationAction) super.setDistance(position, dist);
    }

    @Override
    public String toString() {
        return "TeleportAnimationAction{" +
                "offset=" + offset +
                ", relativeAs=" + relativeAs +
                '}';
    }

}
