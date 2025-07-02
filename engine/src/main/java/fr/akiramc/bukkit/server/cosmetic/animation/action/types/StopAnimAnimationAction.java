package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StopAnimAnimationAction extends HolderAnimationAction {

    public static final String TYPE = "stop_animation";

    private boolean destroyStand;

    public StopAnimAnimationAction() {
    }

    public StopAnimAnimationAction(String id, String animation) {
        super(id, animation);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().removeAnimation(this.animation, this.destroyStand);
    }

    @Override
    public StopAnimAnimationAction setId(String id) {
        return (StopAnimAnimationAction) super.setId(id);
    }

    public boolean destroyStand() {
        return destroyStand;
    }

    public StopAnimAnimationAction setDestroyStand(boolean destroyStand) {
        this.destroyStand = destroyStand;
        return this;
    }

    @Override
    public String toString() {
        return "StopAnimAnimationAction{" +
                "destroyStand=" + destroyStand +
                ", animation='" + animation + '\'' +
                '}';
    }

}
