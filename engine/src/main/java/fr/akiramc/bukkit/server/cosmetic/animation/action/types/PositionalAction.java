package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import org.bukkit.Location;

public abstract class PositionalAction extends AnimationAction {

    protected final AnimationCoordinate coordinate = new AnimationCoordinate();
    protected boolean relativeAs = false;

    protected PositionalAction(AnimationActionType actionType) {
        super(actionType);
    }

    public PositionalAction setDistance(ArmorStandPosition position, double dist) {
        this.coordinate.setDistance(position, dist);
        return this;
    }

    public double getDistance(ArmorStandPosition position){
        return this.coordinate.getDistance(position);
    }

    public boolean isRelativeAs() {
        return relativeAs;
    }

    public PositionalAction setRelativeAs(boolean relativeAs) {
        this.relativeAs = relativeAs;
        return this;
    }

    protected Location position(AnimationEventContext context) {
        Location center = this.relativeAs && context.holder() != null ? context.holder().getLocation() : context.center().clone();
        center = this.coordinate.apply(center);
        return center;
    }

}
