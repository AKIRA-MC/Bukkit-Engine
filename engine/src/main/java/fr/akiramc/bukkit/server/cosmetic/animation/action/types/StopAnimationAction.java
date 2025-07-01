package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StopAnimationAction extends AnimationAction {

    private boolean destroyStand;

    public StopAnimationAction() {
        this(null);
    }

    public StopAnimationAction(String id) {
        super(AnimationActionType.STOP_ANIMATION, id);
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().removeAnimation(this.id, this.destroyStand);
    }

    @Override
    public StopAnimationAction setId(String id) {
        return (StopAnimationAction) super.setId(id);
    }

    public boolean isDestroyStand() {
        return destroyStand;
    }

    public StopAnimationAction setDestroyStand(boolean destroyStand) {
        this.destroyStand = destroyStand;
        return this;
    }

}
