package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StopTimerAction extends TimerAction {

    public StopTimerAction() {
        this(null);
    }

    public StopTimerAction(String id) {
        super(AnimationActionType.STOP_TIMER, id);
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().eventManager().stopTimer(this.id, this.fireEvent);
    }

    @Override
    public StopTimerAction setId(String id) {
        return (StopTimerAction) super.setId(id);
    }

    @Override
    public StopTimerAction setFireEvent(boolean fireEvent) {
        return (StopTimerAction) super.setFireEvent(fireEvent);
    }

}
