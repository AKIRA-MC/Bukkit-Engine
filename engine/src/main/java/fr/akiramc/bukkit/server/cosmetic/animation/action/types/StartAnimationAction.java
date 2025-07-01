package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StartAnimationAction extends AnimationAction {

    private String armorStandId;

    public StartAnimationAction() {
        this(null);
    }

    public StartAnimationAction(String id) {
        super(AnimationActionType.START_ANIMATION, id);
    }

    public String getArmorStandId() {
        return armorStandId;
    }

    public StartAnimationAction setArmorStandId(String armorStandId) {
        this.armorStandId = armorStandId;
        return this;
    }

    @Override
    public StartAnimationAction setId(String id) {
        return (StartAnimationAction) super.setId(id);
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().addAnimation(this.id, this.armorStandId);
    }

}
