package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StopAllTimersAction extends AnimationAction {

    private boolean fireEvent;

    public StopAllTimersAction() {
        super(AnimationActionType.STOP_ALL_TIMERS);
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().eventManager().stopAll(fireEvent);
    }

    public StopAllTimersAction setFireEvent(boolean fireEvent) {
        this.fireEvent = fireEvent;
        return this;
    }

    public boolean doFireEvent() {
        return fireEvent;
    }

}
