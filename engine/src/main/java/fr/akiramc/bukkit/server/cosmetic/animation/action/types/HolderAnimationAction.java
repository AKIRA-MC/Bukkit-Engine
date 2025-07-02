package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;

public abstract class HolderAnimationAction extends AnimationAction {

    protected String animation;

    public HolderAnimationAction() {
    }

    public HolderAnimationAction(String id, String animation) {
        super(id);
        this.animation = animation;
    }

    @Override
    public HolderAnimationAction setId(String id) {
        return (HolderAnimationAction) super.setId(id);
    }

    public String getAnimation() {
        return animation;
    }

    public HolderAnimationAction setAnimation(String animation) {
        this.animation = animation;
        return this;
    }

}
