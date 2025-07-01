package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;

public abstract class AnimationAction extends fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction {

    protected String id;

    protected AnimationAction(AnimationActionType actionType, String id) {
        super(actionType);
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public AnimationAction setId(String id) {
        this.id = id;
        return this;
    }

}
