package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Location;

public abstract class PositionalAnimationAction extends AnimationAction {

    protected AnimationCoordinate offset = new AnimationCoordinate();
    @Getter
    protected boolean relativeAs = false;

    public PositionalAnimationAction() {
    }

    protected PositionalAnimationAction(String id) {
        super(id);
    }

    public PositionalAnimationAction setDistance(ArmorStandPosition position, double dist) {
        this.offset.setDistance(position, dist);
        return this;
    }

    @Override
    public PositionalAnimationAction setId(String id) {
        return (PositionalAnimationAction) super.setId(id);
    }

    public double getDistance(ArmorStandPosition position){
        return this.offset.getDistance(position);
    }

    public PositionalAnimationAction setRelativeAs(boolean relativeAs) {
        this.relativeAs = relativeAs;
        return this;
    }

    protected Location position(AnimationEventContext context) {
        Location center = this.relativeAs && context.holder() != null ? context.holder().getLocation() : context.center().clone();
        center = this.offset.apply(center);
        return center;
    }

    @Accessors(chain = true)
    public static abstract class PositionalDataAction<T> extends PositionalAnimationAction {

        @Getter @Setter
        protected T data;
        private final Class<T> dataType;

        public PositionalDataAction(Class<T> dataType) {
            this.dataType = dataType;
        }

        public PositionalDataAction(String id, Class<T> dataType) {
            super(id);
            this.dataType = dataType;
        }

        @Override
        public PositionalDataAction<T> setId(String id) {
            return (PositionalDataAction<T>) super.setId(id);
        }

    }

}
