package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;

public abstract class TimerAction extends AnimationAction {

    protected String id;
    protected boolean fireEvent = true;

    protected TimerAction(AnimationActionType actionType, String id) {
        super(actionType);
        this.id = id;
    }

    public TimerAction setId(String id) {
        this.id = id;
        return this;
    }

    public String getId() {
        return id;
    }

    public boolean isFireEvent() {
        return fireEvent;
    }

    public TimerAction setFireEvent(boolean fireEvent) {
        this.fireEvent = fireEvent;
        return this;
    }

}
